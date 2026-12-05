package com.cultivate.cropsnhanalyzer.waila;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.common.util.ForgeDirection;

import com.cultivate.cropsnhanalyzer.GrowthMath;
import com.cultivate.cropsnhanalyzer.NutrientBreakdown;
import com.cultivate.cropsnhanalyzer.StatCompare;
import com.cultivate.cropsnhanalyzer.WeedMath;
import com.cultivate.cropsnhanalyzer.config.StyleConfig;
import com.gtnewhorizon.cropsnh.api.ICropCard;
import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.api.ISeedStats;
import com.gtnewhorizon.cropsnh.crops.CropMigrator;
import com.gtnewhorizon.cropsnh.farming.SeedData;
import com.gtnewhorizon.cropsnh.handler.ConfigurationHandler;
import com.gtnewhorizon.cropsnh.reference.Names;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * Everything the tooltip needs about the hovered crop stick.
 *
 * <p>
 * The crop stick's storage, progress and status come from the data CropsNH's own Waila provider asks the server for;
 * the biome and sky access are read from the client world, the same way CropsNH reads them on the server.
 * </p>
 */
final class CropReading {

    /** CropsNH's Waila key for the list of failed growth requirements (a private constant in its provider). */
    private static final String NBT_FAILED_REQUIREMENTS = "wf";
    /** The sides CropsNH takes breeding parents from. */
    private static final ForgeDirection[] NEIGHBOR_SIDES = { ForgeDirection.NORTH, ForgeDirection.SOUTH,
        ForgeDirection.EAST, ForgeDirection.WEST };

    final ICropCard card;
    final ISeedStats stats;
    final boolean sick;
    final boolean requirementsFailed;
    final NutrientBreakdown breakdown;
    /** The nutrient score as CropsNH itself works it out. */
    final int nutrientScore;
    /** The best scanned crop on the 4 sides (of the same crop with Same Species Only), or null when there's none. */
    final ISeedStats bestNeighbor;
    /** With Same Species Only: there are scanned neighbors, but none of them is this crop. */
    final boolean wrongSpecies;
    private final int progress;
    private final BiomeDictionary.Type[] biomeTags;

    private CropReading(ICropCard card, ISeedStats stats, int water, int fertilizer, int progress, boolean sick,
        boolean requirementsFailed, World world, int x, int y, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoordsBody(x, z);
        // CropsNH checks the block above the crop stick.
        boolean canSeeSky = world.canBlockSeeTheSky(x, y + 1, z);
        int likedTagCount;

        this.card = card;
        this.stats = stats;
        this.progress = progress;
        this.sick = sick;
        this.requirementsFailed = requirementsFailed;
        this.biomeTags = BiomeDictionary.getTypesForBiome(biome);
        likedTagCount = (int) card.getLikedBiomeTags()
            .stream()
            .filter(this::isInBiome)
            .count();
        this.breakdown = NutrientBreakdown.of(likedTagCount, biome.rainfall, canSeeSky, water, fertilizer);
        this.nutrientScore = TileEntityCropSticks
            .getNutrientsPerCycle(likedTagCount, biome.rainfall, canSeeSky, water, fertilizer);
        this.bestNeighbor = stats.isAnalyzed() ? bestNeighbor(world, x, y, z, card, StyleConfig.sameSpeciesOnly) : null;
        this.wrongSpecies = stats.isAnalyzed() && this.bestNeighbor == null
            && StyleConfig.sameSpeciesOnly
            && bestNeighbor(world, x, y, z, card, false) != null;
    }

    /** The hovered crop stick's crop, or null when there's none the stats apply to (empty, weeds, migrator). */
    static CropReading of(IWailaDataAccessor accessor) {
        if (!(accessor.getTileEntity() instanceof TileEntityCropSticks te)) return null;
        if (!te.hasCrop() || te.hasWeed()) return null;

        NBTTagCompound nbt = accessor.getNBTData();
        // CropsNH's provider sends the whole tile entity; until the first answer arrives, use the client's copy.
        boolean fromServer = nbt != null && nbt.hasKey(Names.NBT.water, NBT.TAG_INT);
        ISeedData seed = fromServer && nbt.hasKey(Names.NBT.crop, NBT.TAG_COMPOUND)
            ? new SeedData(nbt.getCompoundTag(Names.NBT.crop))
            : te.getSeed();
        if (seed == null || seed.getCrop() instanceof CropMigrator) return null;

        if (fromServer) {
            return new CropReading(
                seed.getCrop(),
                seed.getStats(),
                nbt.getInteger(Names.NBT.water),
                nbt.getInteger(Names.NBT.fertilizer),
                nbt.getInteger(Names.NBT.progress),
                nbt.getBoolean(Names.NBT.sick),
                nbt.hasKey(NBT_FAILED_REQUIREMENTS, NBT.TAG_LIST),
                accessor.getWorld(),
                te.xCoord,
                te.yCoord,
                te.zCoord);
        }
        return new CropReading(
            seed.getCrop(),
            seed.getStats(),
            te.getWaterStorage(),
            te.getFertilizerStorage(),
            te.getGrowthProgress(),
            te.isSick(),
            te.getFailedChecks() != null && !te.getFailedChecks()
                .isEmpty(),
            accessor.getWorld(),
            te.xCoord,
            te.yCoord,
            te.zCoord);
    }

    /**
     * The best scanned crop on the 4 sides, the crops CropsNH breeds from: the highest total, preferring one that
     * doesn't spread weeds on a tie. Reads the client's copies of the crop sticks, which CropsNH sends again whenever a
     * crop is planted, grows a stage or is scanned with a Plant Lens.
     *
     * @param sameSpeciesOnly skip neighbors that aren't {@code card}
     */
    private static ISeedStats bestNeighbor(World world, int x, int y, int z, ICropCard card, boolean sameSpeciesOnly) {
        ISeedStats best = null;
        int bestTotal = 0;
        boolean bestSpreadsWeeds = false;

        for (ForgeDirection side : NEIGHBOR_SIDES) {
            TileEntity te = world.getTileEntity(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
            if (!(te instanceof TileEntityCropSticks crop) || !crop.hasCrop() || crop.hasWeed()) continue;
            ISeedData seed = crop.getSeed();
            if (seed == null || seed.getCrop() instanceof CropMigrator) continue;
            ISeedStats stats = seed.getStats();
            if (stats == null || !stats.isAnalyzed()) continue;
            if (sameSpeciesOnly && !card.getId()
                .equals(
                    seed.getCrop()
                        .getId()))
                continue;

            int total = total(stats);
            boolean spreads = spreadsWeeds(seed.getCrop(), stats);
            if (best == null || StatCompare.isBetterNeighbor(total, spreads, bestTotal, bestSpreadsWeeds)) {
                best = stats;
                bestTotal = total;
                bestSpreadsWeeds = spreads;
            }
        }
        return best;
    }

    static int total(ISeedStats stats) {
        return StatCompare.total(stats.getGrowth(), stats.getGain(), stats.getResistance());
    }

    /** True when a crop with these stats spreads weeds once mature (uses this client's CropsNH weed settings). */
    private static boolean spreadsWeeds(ICropCard card, ISeedStats stats) {
        return ConfigurationHandler.enableWeeds
            && WeedMath.spreadsWeeds(stats.getGrowth(), stats.getResistance(), card.startsSpreadingWeedsAt());
    }

    boolean isInBiome(BiomeDictionary.Type tag) {
        return Arrays.asList(this.biomeTags)
            .contains(tag);
    }

    /** The crop's liked biome tags, sorted by name. */
    List<BiomeDictionary.Type> likedTags() {
        List<BiomeDictionary.Type> sorted = new ArrayList<>(this.card.getLikedBiomeTags());
        sorted.sort(Comparator.comparing(Enum::name));
        return sorted;
    }

    int nutrientsNeeded() {
        return GrowthMath.nutrientsNeeded(this.card.getTier());
    }

    int speedPercent() {
        return GrowthMath.speedPercent(this.nutrientScore, this.card.getTier());
    }

    /** Growth points the crop gains per growth tick, as CropsNH adds them (0 or less: it can't grow). */
    int pointsPerGrowthTick() {
        int rate = TileEntityCropSticks.getGrowthRate(this.nutrientScore, this.card.getTier(), this.stats.getGrowth());
        if (rate <= 0) return rate;
        return (int) (rate * ConfigurationHandler.growthMultiplier);
    }

    boolean isMature() {
        return this.progress >= this.card.getGrowthDuration();
    }

    /** Growth points left until the crop is mature. */
    int pointsToMature() {
        return Math.max(0, this.card.getGrowthDuration() - this.progress);
    }

    /** True when the crop spreads weeds once it is mature (uses this client's CropsNH weed settings). */
    boolean spreadsWeeds() {
        return spreadsWeeds(this.card, this.stats);
    }
}
