package com.cultivate.cropsnhanalyzer;

import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.BASE_GROWTH_SPEED;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.NUTRIENTS_NEEDED_PER_TIER;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.NUTRIENT_POINT_SCALE;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.TICK_RATE;

/**
 * Display helpers around the CropsNH growth formula: what a crop needs, how much faster or slower it grows, and how
 * long that takes. The growth rate itself comes from {@code TileEntityCropSticks.getGrowthRate}.
 */
public final class GrowthMath {

    private static final double GAME_TICKS_PER_SECOND = 20.0;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;
    /** Speed lost per missing (scaled) nutrient point, in percent. */
    private static final int SHORTAGE_PENALTY_PERCENT = 4;
    private static final int FULL_SPEED_PERCENT = 100;

    /** Real time between two growth ticks of a crop stick (12.8 s). */
    public static final double SECONDS_PER_GROWTH_TICK = TICK_RATE / GAME_TICKS_PER_SECOND;

    private GrowthMath() {}

    /** Growth speed before nutrients: the base speed plus the crop's growth stat. */
    public static int baseSpeed(int growth) {
        return BASE_GROWTH_SPEED + growth;
    }

    /** The nutrient score a crop of this tier needs to grow at full speed. */
    public static int nutrientsNeeded(int tier) {
        int scaledNeed = tier * NUTRIENTS_NEEDED_PER_TIER;
        return (scaledNeed + NUTRIENT_POINT_SCALE - 1) / NUTRIENT_POINT_SCALE;
    }

    /**
     * The growth speed in percent of the base speed. Each spare nutrient point adds 5 %; each missing one takes 20 %
     * away, down to 0 % (the crop gets sick).
     */
    public static int speedPercent(int nutrientScore, int tier) {
        int have = nutrientScore * NUTRIENT_POINT_SCALE;
        int need = tier * NUTRIENTS_NEEDED_PER_TIER;
        if (have >= need) {
            return FULL_SPEED_PERCENT + (have - need);
        }
        return Math.max(0, FULL_SPEED_PERCENT - (need - have) * SHORTAGE_PENALTY_PERCENT);
    }

    /** Growth ticks needed to gain {@code points} at {@code pointsPerGrowthTick} (which must be positive). */
    public static int growthTicksFor(int points, int pointsPerGrowthTick) {
        return (points + pointsPerGrowthTick - 1) / pointsPerGrowthTick;
    }

    /** Real time, in whole seconds, that a number of growth ticks takes. */
    public static long secondsFor(int growthTicks) {
        return Math.round(growthTicks * SECONDS_PER_GROWTH_TICK);
    }

    /** Formats seconds as {@code 1h 2m 3s}, {@code 4m 5s} or {@code 6s}. */
    public static String formatDuration(long seconds) {
        long hours = seconds / SECONDS_PER_HOUR;
        long minutes = (seconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE;
        long rest = seconds % SECONDS_PER_MINUTE;
        if (hours > 0) {
            return hours + "h " + minutes + "m " + rest + "s";
        }
        if (minutes > 0) {
            return minutes + "m " + rest + "s";
        }
        return rest + "s";
    }
}
