package com.cultivate.cropsnhanalyzer.waila;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.Constants.NBT;

import com.cultivate.cropsnhanalyzer.GrowthMath;
import com.cultivate.cropsnhanalyzer.NutrientBreakdown;
import com.cultivate.cropsnhanalyzer.SoilLevel;
import com.cultivate.cropsnhanalyzer.StatCompare;
import com.cultivate.cropsnhanalyzer.WeedMath;
import com.cultivate.cropsnhanalyzer.api.CropCollection;
import com.cultivate.cropsnhanalyzer.config.LineMode;
import com.cultivate.cropsnhanalyzer.config.LinesConfig;
import com.cultivate.cropsnhanalyzer.config.StyleConfig;
import com.gtnewhorizon.cropsnh.api.ICropCard;
import com.gtnewhorizon.cropsnh.api.ICropStickTile;
import com.gtnewhorizon.cropsnh.api.ISeedData;
import com.gtnewhorizon.cropsnh.api.ISeedStats;
import com.gtnewhorizon.cropsnh.crops.CropMigrator;
import com.gtnewhorizon.cropsnh.farming.SeedData;
import com.gtnewhorizon.cropsnh.handler.ConfigurationHandler;
import com.gtnewhorizon.cropsnh.reference.Constants;
import com.gtnewhorizon.cropsnh.reference.Names;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

/**
 * Builds this mod's tooltip lines for a crop stick, following the line and style options, and colors the numbers in
 * CropsNH's Stats and Soil lines.
 *
 * <p>
 * Lines come in a fixed order: stat total, neighbor comparison, nutrients, sources, liked biomes, speed and time to
 * mature, full growth, weed warning.
 * Each line goes to the view its option picks: the normal tooltip or the one shown while Waila's "Expand Tooltip" key
 * is held, which comes after it.
 * </p>
 */
final class CropTooltip {

    private static final String LANG_PREFIX = "cropsnhanalyzer.";
    /** CropsNH's lang key for its "Stats -- Growth: 1 Gain: 2 Resistance: 3" line. */
    private static final String CROPSNH_STATS_KEY = "cropsnh_tooltip.plantLens.stats";
    /** CropsNH's lang key for its "Soil -- Fertilizer: 1 Water: 2 Weed-EX: 3" line. */
    private static final String CROPSNH_SOIL_KEY = "cropsnh_tooltip.plantLens.soil";
    private static final String LIST_SEPARATOR = ", ";
    private static final int PERCENT = 100;

    private CropTooltip() {}

    /** This mod's lines for one view: {@link LineMode#ALWAYS} or {@link LineMode#SHIFT}. */
    static List<String> lines(CropReading crop, LineMode view) {
        List<String> lines = new ArrayList<>();
        // CropsNH hides the stats until the seed is scanned.
        boolean analyzed = crop.stats.isAnalyzed();

        if (LinesConfig.notCollected == view && CropCollection.isMissing(crop.card)) {
            lines.add(notCollectedLine());
        }
        if (analyzed && LinesConfig.statTotal == view) {
            lines.add(totalLine(crop));
        }
        if (analyzed && LinesConfig.neighborComparison == view && crop.bestNeighbor != null) {
            lines.add(comparisonLine(crop));
        }
        if (LinesConfig.nutrients == view) {
            lines.add(nutrientsLine(crop));
        }
        if (LinesConfig.nutrientSources == view) {
            lines.add(sourcesLine(crop));
        }
        if (LinesConfig.likedBiomes == view && !crop.card.getLikedBiomeTags()
            .isEmpty()) {
            lines.add(likesLine(crop));
        }
        // The speed and times would give the growth stat away.
        if (!analyzed) return lines;

        addSpeedLines(crop, view, lines);
        if (LinesConfig.fullGrowth == view && crop.pointsPerGrowthTick() > 0) {
            lines.add(
                translate(
                    "fullGrowth",
                    duration(GrowthMath.growthTicksFor(crop.card.getGrowthDuration(), crop.pointsPerGrowthTick()))));
        }
        if (LinesConfig.weedWarning == view && crop.spreadsWeeds()) {
            lines.add(weedLine(crop));
        }
        return lines;
    }

    /**
     * Colors the numbers in CropsNH's Stats line: the number color, green at the maximum, and the growth stat red when
     * the crop spreads weeds once grown. Leaves the tooltip alone when the line isn't there as expected.
     */
    static void colorStatsLine(CropReading crop, List<String> tip) {
        ISeedStats stats = crop.stats;
        boolean redGrowth = StyleConfig.redGrowthStat && crop.spreadsWeeds();
        String line;
        int index;

        if (!stats.isAnalyzed() || !(StyleConfig.colorStatsLine || redGrowth)) return;
        line = StatCollector
            .translateToLocalFormatted(CROPSNH_STATS_KEY, stats.getGrowth(), stats.getGain(), stats.getResistance());
        index = tip.indexOf(line);
        if (index < 0) return;
        tip.set(
            index,
            StatCollector.translateToLocalFormatted(
                CROPSNH_STATS_KEY,
                redGrowth ? colored(EnumChatFormatting.RED, stats.getGrowth()) : stat(stats.getGrowth()),
                stat(stats.getGain()),
                stat(stats.getResistance())));
    }

    /**
     * Colors the numbers in CropsNH's Soil line by how good they are: green, yellow or red (see {@link SoilLevel}).
     * Shows on empty crop sticks too. Leaves the tooltip alone when the line isn't there as expected.
     */
    static void colorSoilLine(TileEntityCropSticks te, NBTTagCompound nbt, List<String> tip) {
        int fertilizer;
        int water;
        int weedEx;
        int index;

        if (!StyleConfig.colorSoilLine) return;
        // The same numbers CropsNH's provider reads, 0 until the server's answer arrives.
        fertilizer = nbt.getInteger(Names.NBT.fertilizer);
        water = nbt.getInteger(Names.NBT.water);
        weedEx = nbt.getInteger(Names.NBT.weedEX);
        index = tip.indexOf(
            StatCollector.translateToLocalFormatted(
                CROPSNH_SOIL_KEY,
                formatNumber(fertilizer),
                formatNumber(water),
                formatNumber(weedEx)));
        if (index < 0) return;
        tip.set(
            index,
            StatCollector.translateToLocalFormatted(
                CROPSNH_SOIL_KEY,
                soilNumber(
                    SoilLevel.fertilizer(
                        fertilizer,
                        ConfigurationHandler.medFertilizerBreedingThreshold,
                        ConfigurationHandler.highFertilizerBreedingThreshold),
                    fertilizer),
                soilNumber(SoilLevel.water(water), water),
                soilNumber(SoilLevel.weedEx(weedEx, needsWeedEx(te, nbt)), weedEx)));
    }

    /**
     * Whether weeds or sickness can reach the crop stick: weeds grow on empty sticks by themselves, and a crop gets
     * sick
     * from a neighbor that spreads weeds or is sick, unless its resistance is at the maximum. An unscanned crop counts
     * as below the maximum, so the color doesn't give its resistance away.
     */
    private static boolean needsWeedEx(TileEntityCropSticks te, NBTTagCompound nbt) {
        ISeedData seed;
        ISeedStats stats;

        if (te.hasWeed()) return false;
        if (!te.hasCrop()) return true;
        seed = nbt.hasKey(Names.NBT.crop, NBT.TAG_COMPOUND) ? new SeedData(nbt.getCompoundTag(Names.NBT.crop))
            : te.getSeed();
        if (seed == null || seed.getCrop() instanceof CropMigrator) return false;
        stats = seed.getStats();
        if (stats.isAnalyzed() && stats.getResistance() >= Constants.MAX_SEED_STAT) return false;
        return hasSickeningNeighbor(te);
    }

    /**
     * Whether a crop on the 4 sides can make this one sick: a weed plant, a crop that spreads weeds or a sick crop.
     * Read
     * from the client's copies of the neighbors, the same ones the Total line compares with.
     */
    private static boolean hasSickeningNeighbor(TileEntityCropSticks te) {
        for (ICropStickTile neighbor : te.getNeighbours()) {
            ISeedData seed = neighbor.getSeed();
            ICropCard card;

            if (!neighbor.hasCrop() || seed == null) continue;
            // A young weed spreads once it's half grown.
            if (neighbor.hasWeed() || neighbor.isSick()) return true;
            card = seed.getCrop();
            if (card != null && card.spreadsWeeds(neighbor)) return true;
        }
        return false;
    }

    private static String soilNumber(SoilLevel level, int value) {
        EnumChatFormatting color;

        switch (level) {
            case GOOD:
                color = EnumChatFormatting.GREEN;
                break;
            case BAD:
                color = EnumChatFormatting.RED;
                break;
            default:
                color = EnumChatFormatting.YELLOW;
                break;
        }
        return colored(color, formatNumber(value));
    }

    /** One seed stat for the Stats line: green at the maximum (31), otherwise in the number color. */
    private static String stat(int value) {
        if (!StyleConfig.colorStatsLine) return String.valueOf(value);
        return value >= Constants.MAX_SEED_STAT ? colored(EnumChatFormatting.GREEN, value) : number(value);
    }

    /**
     * "Total: 74 / 93", with how it compares to the best scanned neighbor when there is one, or "incorrect species"
     * when every scanned neighbor is another crop (with Same Species Only).
     */
    private static String totalLine(CropReading crop) {
        int total = CropReading.total(crop.stats);
        String amount = total >= StatCompare.MAX_TOTAL ? colored(EnumChatFormatting.GREEN, total) : number(total);
        String max = number(StatCompare.MAX_TOTAL);
        int bestTotal;
        String difference;
        String verdict;

        if (crop.wrongSpecies) {
            return translate(
                "total.compared",
                amount,
                max,
                colored(EnumChatFormatting.RED, translate("compare.species")));
        }
        if (crop.bestNeighbor == null) {
            return translate("total", amount, max);
        }
        bestTotal = CropReading.total(crop.bestNeighbor);
        difference = (total > bestTotal ? "+" : "") + (total - bestTotal);
        switch (StatCompare.verdict(total, bestTotal, crop.spreadsWeeds())) {
            case UPGRADE:
                verdict = colored(EnumChatFormatting.GREEN, translate("compare.upgrade", difference));
                break;
            case SPREADS_WEEDS:
                verdict = colored(EnumChatFormatting.RED, translate("compare.weeds", difference));
                break;
            case SAME:
                verdict = translate("compare.same");
                break;
            default:
                verdict = colored(EnumChatFormatting.RED, translate("compare.worse", difference));
                break;
        }
        return translate("total.compared", amount, max, verdict);
    }

    /** Growth, gain and resistance each against the best scanned neighbor. */
    private static String comparisonLine(CropReading crop) {
        ISeedStats mine = crop.stats;
        ISeedStats best = crop.bestNeighbor;

        return translate(
            "compare.stats",
            statDifference(mine.getGrowth() - best.getGrowth()),
            statDifference(mine.getGain() - best.getGain()),
            statDifference(mine.getResistance() - best.getResistance()));
    }

    /** "+2" in green, "-1" in red, "0" in the number color. */
    private static String statDifference(int difference) {
        if (difference > 0) return colored(EnumChatFormatting.GREEN, "+" + difference);
        if (difference < 0) return colored(EnumChatFormatting.RED, difference);
        return number(difference);
    }

    private static String nutrientsLine(CropReading crop) {
        int needed = crop.nutrientsNeeded();
        EnumChatFormatting color = crop.nutrientScore >= needed ? EnumChatFormatting.GREEN : EnumChatFormatting.RED;
        int change = crop.speedPercent() - PERCENT;

        return translate(
            "nutrients",
            colored(color, crop.nutrientScore),
            number(needed),
            colored(color, (change >= 0 ? "+" : "") + change + "%"));
    }

    private static String sourcesLine(CropReading crop) {
        NutrientBreakdown parts = crop.breakdown;
        List<String> sources = new ArrayList<>();

        sources.add(translate("source.base", number(parts.base)));
        sources.add(source("source.water", parts.water, NutrientBreakdown.MAX_WATER));
        sources.add(source("source.fertilizer", parts.fertilizer, NutrientBreakdown.MAX_FERTILIZER));
        sources.add(source("source.sky", parts.skyAccess, NutrientBreakdown.MAX_SKY_ACCESS));
        sources.add(
            source(
                parts.isBiomeFromHumidity() ? "source.humidity" : "source.biome",
                parts.biome(),
                NutrientBreakdown.MAX_BIOME));
        return translate("sources", String.join(LIST_SEPARATOR, sources));
    }

    /** One nutrient source: "+10 water", or "10/10 water" with maximums shown. */
    private static String source(String key, int value, int max) {
        String amount = StyleConfig.showSourceMaximums ? value + "/" + max : "+" + value;

        if (value == 0 && StyleConfig.redEmptySources) {
            return colored(EnumChatFormatting.RED, translate(key, amount));
        }
        return translate(key, number(amount));
    }

    /** The crop's liked biome tags, the ones this biome has in green. */
    private static String likesLine(CropReading crop) {
        List<String> names = new ArrayList<>();

        for (BiomeDictionary.Type tag : crop.likedTags()) {
            String name = biomeTagName(tag);
            names.add(crop.isInBiome(tag) ? colored(EnumChatFormatting.GREEN, name) : name);
        }
        return translate("likes", String.join(LIST_SEPARATOR, names));
    }

    /**
     * The growth speed and the time to mature: one line when both show in this view, otherwise each on its own. A
     * crop that can't grow gets one line saying why instead, in the more visible view of the two lines, so the warning
     * doesn't hide behind the Expand Tooltip key while the time to mature always shows.
     */
    private static void addSpeedLines(CropReading crop, LineMode view, List<String> lines) {
        boolean speedHere = LinesConfig.growthSpeed == view;
        boolean timeHere = LinesConfig.timeToMature == view && !crop.isMature();
        int points;
        String speed;

        // CropsNH already says a sick crop can't grow.
        if (crop.sick) return;

        points = crop.pointsPerGrowthTick();
        if (points <= 0) {
            if (LineMode.mostVisible(LinesConfig.growthSpeed, LinesConfig.timeToMature) == view) {
                // A crop with maximum resistance never gets sick, it just doesn't grow.
                boolean immune = crop.stats.getResistance() >= Constants.MAX_SEED_STAT;
                lines.add(translate(immune ? "speed.none" : "speed.sick"));
            }
            return;
        }

        speed = number("+" + points);
        if (speedHere && timeHere) {
            lines.add(
                crop.requirementsFailed ? translate("speed.paused", speed)
                    : translate("speed.mature", speed, timeToMature(crop, points)));
            return;
        }
        if (speedHere) {
            lines.add(translate("speed", speed));
        }
        if (timeHere) {
            lines.add(
                crop.requirementsFailed ? translate("mature.paused") : translate("mature", timeToMature(crop, points)));
        }
    }

    private static String timeToMature(CropReading crop, int pointsPerGrowthTick) {
        return duration(GrowthMath.growthTicksFor(crop.pointsToMature(), pointsPerGrowthTick));
    }

    /** "5m 58s", or "5m 58s (28 growth ticks)" with growth ticks shown. */
    static String duration(int growthTicks) {
        String time = number(GrowthMath.formatDuration(GrowthMath.secondsFor(growthTicks)));

        return StyleConfig.showGrowthTicks ? time + translate("ticks", number(growthTicks)) : time;
    }

    /** Uses this client's CropsNH weed settings, the same as the weed check itself. */
    private static String weedLine(CropReading crop) {
        int growth = crop.stats.getGrowth();
        // Resistance has to reach the growth stat to stop it.
        String resistanceNeeded = number(growth);

        if (!crop.isMature()) {
            return translate("weeds.later", resistanceNeeded);
        }
        return translate(
            "weeds.now",
            number(WeedMath.spreadChancePercent(growth, ConfigurationHandler.weedSpreadChance) + "%"),
            resistanceNeeded);
    }

    /** "New: not in your Crop Journal yet, press K to add it". */
    private static String notCollectedLine() {
        String key = CropCollection.addKey();
        return key == null ? translate("collection.missing", CropCollection.name())
            : translate("collection.missingKey", CropCollection.name(), number(key));
    }

    static String translate(String key, Object... args) {
        return StatCollector.translateToLocalFormatted(LANG_PREFIX + key, args);
    }

    static String colored(EnumChatFormatting color, Object value) {
        return color.toString() + value + EnumChatFormatting.RESET;
    }

    /** A number in the color picked in the options. */
    static String number(Object value) {
        String code = StyleConfig.numberColor.code();

        return code.isEmpty() ? String.valueOf(value) : code + value + EnumChatFormatting.RESET;
    }

    /** "FOREST" becomes "Forest", "LUSH" becomes "Lush". */
    private static String biomeTagName(BiomeDictionary.Type tag) {
        String name = tag.name()
            .toLowerCase(Locale.ROOT)
            .replace('_', ' ');
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
