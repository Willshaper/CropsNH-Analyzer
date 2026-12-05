package com.cultivate.cropsnhanalyzer.waila;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.cultivate.cropsnhanalyzer.BreedingMath;
import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.gtnewhorizon.cropsnh.api.IBreedingRequirement;
import com.gtnewhorizon.cropsnh.api.ICropCard;
import com.gtnewhorizon.cropsnh.api.ICropMutation;
import com.gtnewhorizon.cropsnh.api.ICropStickTile;
import com.gtnewhorizon.cropsnh.api.IGrowthRequirement;
import com.gtnewhorizon.cropsnh.api.IMutationPool;
import com.gtnewhorizon.cropsnh.api.ISeedStats;
import com.gtnewhorizon.cropsnh.api.IWorldBreedingRequirement;
import com.gtnewhorizon.cropsnh.api.IWorldGrowthRequirement;
import com.gtnewhorizon.cropsnh.farming.registries.MutationRegistry;
import com.gtnewhorizon.cropsnh.farming.requirements.SubSoilRequirement;
import com.gtnewhorizon.cropsnh.farming.requirements.breeding.MachineOnlyBreedingRequirement;
import com.gtnewhorizon.cropsnh.farming.requirements.growth.MaxLightLevelGrowthRequirement;
import com.gtnewhorizon.cropsnh.farming.requirements.growth.MinLightLevelGrowthRequirement;
import com.gtnewhorizon.cropsnh.handler.ConfigurationHandler;
import com.gtnewhorizon.cropsnh.reference.Names;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * What can grow on the hovered empty cross crop stick, worked out the way CropsNH 2.0.142 picks it
 * ({@code TileEntityCropSticks.attemptBreeding}): half the attempts spread a grown neighbor, the rest breed the grown
 * neighbors through a fixed mutation or a mutation pool, and the result has to suit the soil under the stick.
 *
 * <p>
 * Everything is read from the client: CropsNH registers its mutations on both sides, and the neighbors, soil and
 * sub-soil are in the client world. A neighbor's growth only reaches the client when it grows a stage.
 * </p>
 */
final class BreedingReading {

    /** "Needs a block of iron under it to grow" and the like, from CropsNH's English lang file. */
    private static final Pattern SUB_SOIL_TEXT = Pattern
        .compile("Needs (a block from |a block of |an? )?(.+) under it to grow");
    private static final Pattern TOPSOIL_TEXT = Pattern.compile("Grows on (.+)");
    private static final String BLOCK_FROM = "a block from ";
    /** The soil list of crops that grow on any soil, which needs no mention. */
    private static final String ANY_SOIL_KEY = ".global.";
    private static final double CROSSING_SHARE = 0.5;

    /** One crop that can grow here, or could if its requirements were met. */
    static final class Entry {

        final ICropCard card;
        /** Chance per breeding attempt. */
        double chance;
        /** Topsoil, sub-soil and anything else the crop needs, with whether it's met here. */
        final Map<String, Boolean> requirements = new LinkedHashMap<>();
        /** The topsoil, like "T: Stone", or null when any soil will do. */
        String topsoil;
        /** Growth, gain and resistance as {min, max}, or null while a parent is unscanned. */
        int[][] stats;
        boolean statsUnknown;

        Entry(ICropCard card) {
            this.card = card;
        }

        String name() {
            return StatCollector.translateToLocal(this.card.getUnlocalizedName());
        }
    }

    /** A neighbor that isn't grown far enough to breed yet. */
    static final class NotReady {

        final String name;
        final int growthPercent;
        final int neededPercent;

        NotReady(String name, int growthPercent, int neededPercent) {
            this.name = name;
            this.growthPercent = growthPercent;
            this.neededPercent = neededPercent;
        }
    }

    final List<Entry> possible;
    final List<Entry> blocked;
    final List<NotReady> notReady = new ArrayList<>();
    /** Chance that one breeding attempt plants a crop. */
    final double cropPerAttempt;
    /** Chance per growth tick that weeds grow when no crop does (0 with Weed-EX or weeds off). */
    final double weedChance;

    private static BreedingReading lastReading;
    private static long lastTime;
    private static int lastWeedEX;

    private final Map<ICropCard, Entry> possibleByCard = new LinkedHashMap<>();
    private final Map<ICropCard, Entry> blockedByCard = new LinkedHashMap<>();
    private final TileEntityCropSticks stick;
    private final World world;

    private BreedingReading(TileEntityCropSticks stick, World world, int weedEX) {
        List<ICropStickTile> neighbors = stick.getNeighbours();
        List<ICropStickTile> crossing;
        List<ICropStickTile> breeding;

        this.stick = stick;
        this.world = world;
        neighbors.removeIf(n -> n == null || !n.hasCrop() || n.hasWeed());
        crossing = neighbors.stream()
            .filter(ICropStickTile::canCross)
            .collect(Collectors.toList());
        breeding = neighbors.stream()
            .filter(ICropStickTile::canBreed)
            .collect(Collectors.toList());
        for (ICropStickTile neighbor : neighbors) {
            float needed = neighbor.getSeed()
                .getCrop()
                .getBreedingThreshold();
            if (needed >= 0.0f && !neighbor.canBreed()) {
                this.notReady.add(
                    new NotReady(
                        StatCollector.translateToLocal(
                            neighbor.getSeed()
                                .getCrop()
                                .getUnlocalizedName()),
                        Math.round(neighbor.getGrowthPercent() * 100),
                        Math.round(needed * 100)));
            }
        }

        double breedShare = 1.0;
        if (!crossing.isEmpty()) {
            breedShare = 1.0 - CROSSING_SHARE;
            for (ICropStickTile parent : crossing) {
                ICropCard card = parent.getSeed()
                    .getCrop();
                this.addResult(card, CROSSING_SHARE / crossing.size(), sameCrop(crossing, card), null);
            }
        }
        if (breeding.size() >= 2) {
            this.addBreeding(breeding, breedShare);
        }

        this.possible = sorted(this.possibleByCard.values());
        this.blockedByCard.keySet()
            .removeAll(this.possibleByCard.keySet());
        this.blocked = sorted(this.blockedByCard.values());
        this.cropPerAttempt = this.possible.stream()
            .mapToDouble(e -> e.chance)
            .sum();
        this.weedChance = ConfigurationHandler.enableWeeds && weedEX <= 0 ? 1.0 / ConfigurationHandler.weedSpawnChance
            : 0.0;
    }

    /** The hovered stick's prediction, or null when it isn't an empty cross crop stick. */
    static BreedingReading of(IWailaDataAccessor accessor) {
        if (!(accessor.getTileEntity() instanceof TileEntityCropSticks stick)) return null;
        if (!stick.isCrossCrop() || stick.hasCrop()) return null;
        NBTTagCompound nbt = accessor.getNBTData();
        int weedEX = nbt != null ? nbt.getInteger(Names.NBT.weedEX) : 0;
        long time = accessor.getWorld()
            .getTotalWorldTime();
        // Waila asks for the body, whether there is a Shift view and the Shift view on the same tick.
        if (lastReading == null || lastReading.stick != stick || lastTime != time || lastWeedEX != weedEX) {
            lastReading = new BreedingReading(stick, accessor.getWorld(), weedEX);
            lastTime = time;
            lastWeedEX = weedEX;
        }
        return lastReading;
    }

    /** The share of what grows that is weeds rather than a crop. */
    double weedShare() {
        return BreedingMath.weedShare(this.cropPerAttempt, ConfigurationHandler.breedingChance, this.weedChance);
    }

    /** The chance that {@code entry} is what grows, out of everything that can (weeds included). */
    double share(Entry entry) {
        return entry.chance / this.cropPerAttempt * (1.0 - this.weedShare());
    }

    /** Average growth ticks until a crop or weeds grow, or 0 when no crop can. */
    double averageGrowthTicks() {
        double perTick = BreedingMath
            .somethingPerGrowthTick(this.cropPerAttempt, ConfigurationHandler.breedingChance, this.weedChance);
        return this.cropPerAttempt <= 0.0 ? 0.0 : BreedingMath.averageGrowthTicks(perTick);
    }

    /** Breeding as CropsNH does it: one random fixed mutation, or a random pool when it fails or there's none. */
    private void addBreeding(List<ICropStickTile> parents, double share) {
        ArrayList<ICropCard> species = parents.stream()
            .map(
                p -> p.getSeed()
                    .getCrop())
            .collect(Collectors.toCollection(ArrayList::new));
        List<ICropMutation> mutations = MutationRegistry.instance.getPossibleDeterministicMutations(species);
        double poolShare = share;

        if (mutations != null && !mutations.isEmpty()) {
            poolShare = 0.0;
            for (ICropMutation mutation : mutations) {
                double mutationShare = share / mutations.size();
                List<ICropStickTile> used = parents.stream()
                    .filter(
                        p -> mutation.getParents()
                            .contains(
                                p.getSeed()
                                    .getCrop()))
                    .collect(Collectors.toList());
                if (mutation.canBreed(
                    species,
                    this.world,
                    this.stick,
                    this.stick.xCoord,
                    this.stick.yCoord,
                    this.stick.zCoord)) {
                    this.addResult(mutation.getOutput(), mutationShare, used, mutation);
                } else {
                    this.addBlocked(mutation.getOutput(), mutationShare, mutation);
                    poolShare += mutationShare;
                }
            }
        }
        if (poolShare <= 0.0) return;

        List<IMutationPool> pools = MutationRegistry.instance.getPossiblePoolMutations(species);
        if (pools == null || pools.isEmpty()) return;
        for (IMutationPool pool : pools) {
            List<ICropCard> members = new ArrayList<>(pool.getMembers());
            List<ICropStickTile> used = parents.stream()
                .filter(
                    p -> pool.contains(
                        p.getSeed()
                            .getCrop()))
                .collect(Collectors.toList());
            for (ICropCard member : members) {
                this.addResult(member, poolShare / pools.size() / members.size(), used, null);
            }
        }
    }

    /** A crop a breeding attempt picks: it grows if it suits this stick, otherwise the attempt plants nothing. */
    private void addResult(ICropCard card, double chance, List<ICropStickTile> parents, ICropMutation mutation) {
        Map<String, Boolean> requirements = this.requirements(card, mutation);
        boolean viable = this.stick.isValidSoilForCrop(card) && this.stick.wouldCropBeAbleToGrow(card);

        if (!viable) {
            this.addBlocked(card, chance, mutation);
            return;
        }
        Entry entry = this.possibleByCard.computeIfAbsent(card, Entry::new);
        entry.chance += chance;
        entry.topsoil = topsoil(card);
        entry.requirements.putAll(requirements);
        mergeStats(entry, parents);
    }

    /** A crop that can't grow here; its chance is what it would get if it could, to list the likeliest first. */
    private void addBlocked(ICropCard card, double chance, ICropMutation mutation) {
        Entry entry = this.blockedByCard.computeIfAbsent(card, Entry::new);
        entry.chance += chance;
        entry.topsoil = topsoil(card);
        entry.requirements.putAll(this.requirements(card, mutation));
    }

    /**
     * Topsoil (unless any soil will do) and sub-soil, then the light or Crop Breeder rules that stop it here.
     */
    private Map<String, Boolean> requirements(ICropCard card, ICropMutation mutation) {
        Map<String, Boolean> requirements = new LinkedHashMap<>();
        Map<String, Boolean> others = new LinkedHashMap<>();
        String topsoil = topsoil(card);
        List<Object> checked = new ArrayList<>();
        int x = this.stick.xCoord;
        int y = this.stick.yCoord;
        int z = this.stick.zCoord;

        if (topsoil != null) {
            requirements.put(topsoil, this.stick.isValidSoilForCrop(card));
        }
        Iterable<IGrowthRequirement> growthRequirements = card.getGrowthRequirements();
        if (growthRequirements != null) {
            for (IGrowthRequirement requirement : growthRequirements) {
                if (!(requirement instanceof IWorldGrowthRequirement worldRequirement)
                    || worldRequirement.onlyPreventsHarvest()) continue;
                boolean met = worldRequirement.canGrow(this.world, this.stick, x, y, z);
                checked.add(requirement);
                if (requirement instanceof SubSoilRequirement) {
                    requirements.put(shortSubSoil(requirement.getDescription()), met);
                } else if (!met) {
                    others.put(lightOrOther(requirement), false);
                }
            }
        }
        if (mutation != null) {
            for (IBreedingRequirement requirement : mutation.getRequirements()) {
                if (checked.contains(requirement)) continue;
                if (requirement instanceof MachineOnlyBreedingRequirement) {
                    others.put(StatCollector.translateToLocal("cropsnhanalyzer.breeding.machineOnly"), false);
                } else if (requirement instanceof SubSoilRequirement subSoil) {
                    requirements.put(
                        shortSubSoil(subSoil.getDescription()),
                        subSoil.canBreed(new ArrayList<>(), this.world, this.stick, x, y, z));
                } else if (requirement instanceof IWorldBreedingRequirement worldRequirement) {
                    others.put(
                        requirement.getDescription(),
                        worldRequirement.canBreed(new ArrayList<>(), this.world, this.stick, x, y, z));
                }
            }
        }
        requirements.putAll(others);
        return requirements;
    }

    /** The crop's topsoil, like "T: Dirt or grass", or null when any soil will do. */
    private static String topsoil(ICropCard card) {
        String soilKey = card.getSoilTypes()
            .getUnlocalizedItemTooltip();
        return soilKey.contains(ANY_SOIL_KEY) ? null : shortTopsoil(StatCollector.translateToLocal(soilKey));
    }

    private static String lightOrOther(IGrowthRequirement requirement) {
        if (requirement instanceof MinLightLevelGrowthRequirement) {
            return StatCollector.translateToLocal("cropsnhanalyzer.breeding.moreLight");
        }
        if (requirement instanceof MaxLightLevelGrowthRequirement) {
            return StatCollector.translateToLocal("cropsnhanalyzer.breeding.lessLight");
        }
        return requirement.getDescription();
    }

    /** "Needs a block of iron under it to grow" becomes "B: Iron"; other languages keep the whole text. */
    static String shortSubSoil(String description) {
        Matcher matcher = SUB_SOIL_TEXT.matcher(description);
        if (!matcher.matches()) return description;
        String name = capitalize(matcher.group(2));
        return labeled(BreedingConfig.subSoilLabel, BLOCK_FROM.equals(matcher.group(1)) ? name + " block" : name);
    }

    /** "Grows on dirt or grass" becomes "T: Dirt or grass"; other languages keep the whole text. */
    static String shortTopsoil(String tooltip) {
        Matcher matcher = TOPSOIL_TEXT.matcher(tooltip);
        if (!matcher.matches()) return tooltip;
        return labeled(BreedingConfig.topsoilLabel, capitalize(matcher.group(1)));
    }

    /** "T: Farmland" with the label from the options, or just the name when the label is empty. */
    private static String labeled(String label, String name) {
        String trimmed = label == null ? "" : label.trim();
        return trimmed.isEmpty() ? name
            : StatCollector.translateToLocalFormatted("cropsnhanalyzer.breeding.labeled", trimmed, name);
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /** Widens the entry's stat ranges by what these parents can give; unknown while any parent is unscanned. */
    private static void mergeStats(Entry entry, List<ICropStickTile> parents) {
        if (entry.statsUnknown || parents.isEmpty()) return;
        for (ICropStickTile parent : parents) {
            if (!parent.getSeed()
                .getStats()
                .isAnalyzed()) {
                entry.statsUnknown = true;
                entry.stats = null;
                return;
            }
        }
        int[] variations = variations(
            parents.size() <= 1,
            parents.stream()
                .mapToInt(ICropStickTile::getFertilizerStorage)
                .min()
                .orElse(0));
        int[][] ranges = { range(parents, variations, ISeedStats::getGrowth),
            range(parents, variations, ISeedStats::getGain), range(parents, variations, ISeedStats::getResistance) };
        if (entry.stats == null) {
            entry.stats = ranges;
            return;
        }
        for (int i = 0; i < ranges.length; i++) {
            entry.stats[i][0] = Math.min(entry.stats[i][0], ranges[i][0]);
            entry.stats[i][1] = Math.max(entry.stats[i][1], ranges[i][1]);
        }
    }

    private static int[] range(List<ICropStickTile> parents, int[] variations, ToIntFunction<ISeedStats> stat) {
        int[] values = parents.stream()
            .mapToInt(
                p -> stat.applyAsInt(
                    p.getSeed()
                        .getStats()))
            .toArray();
        return BreedingMath.statRange(values, variations);
    }

    /** CropsNH's {@code getStatVariation}: spreading or breeding arrays, by the least fertilizer among the parents. */
    private static int[] variations(boolean singleParent, int minFertilizer) {
        if (singleParent) {
            if (minFertilizer >= ConfigurationHandler.highFertilizerSpreadingThreshold) {
                return ConfigurationHandler.highFertilizerSpreadingVariations;
            }
            if (minFertilizer >= ConfigurationHandler.medFertilizerSpreadingThreshold) {
                return ConfigurationHandler.medFertilizerSpreadingVariations;
            }
            return ConfigurationHandler.lowFertilizerSpreadingVariations;
        }
        if (minFertilizer >= ConfigurationHandler.highFertilizerBreedingThreshold) {
            return ConfigurationHandler.highFertilizerBreedingVariations;
        }
        if (minFertilizer >= ConfigurationHandler.medFertilizerBreedingThreshold) {
            return ConfigurationHandler.medFertilizerBreedingVariations;
        }
        return ConfigurationHandler.lowFertilizerBreedingVariations;
    }

    private static List<ICropStickTile> sameCrop(List<ICropStickTile> parents, ICropCard card) {
        return parents.stream()
            .filter(
                p -> p.getSeed()
                    .getCrop() == card)
            .collect(Collectors.toList());
    }

    private static List<Entry> sorted(Collection<Entry> entries) {
        List<Entry> list = new ArrayList<>(entries);
        // Ties by name, so crops with the same chance keep their order from one look to the next.
        list.sort(
            Comparator.comparingDouble((Entry e) -> -e.chance)
                .thenComparing(Entry::name));
        return list;
    }
}
