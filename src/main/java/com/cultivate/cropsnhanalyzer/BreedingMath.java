package com.cultivate.cropsnhanalyzer;

import java.util.Locale;

import com.gtnewhorizon.cropsnh.reference.Constants;

/** Chances, times and stat ranges for what grows on an empty cross crop stick. */
public final class BreedingMath {

    private static final double PERCENT = 100.0;

    private BreedingMath() {}

    /**
     * The chance per growth tick that something grows: a crop from a breeding attempt, or else weeds.
     *
     * @param cropPerAttempt chance that one breeding attempt plants a crop
     * @param breedingChance CropsNH's "Breeding Chance" setting (one attempt in this many growth ticks)
     * @param weedChance     chance per growth tick that weeds grow when no crop does (0 with Weed-EX or weeds off)
     */
    public static double somethingPerGrowthTick(double cropPerAttempt, int breedingChance, double weedChance) {
        double crop = cropPerAttempt / breedingChance;
        return crop + (1.0 - crop) * weedChance;
    }

    /** The share of what grows that is weeds rather than a crop (see {@link #somethingPerGrowthTick}). */
    public static double weedShare(double cropPerAttempt, int breedingChance, double weedChance) {
        double crop = cropPerAttempt / breedingChance;
        double something = somethingPerGrowthTick(cropPerAttempt, breedingChance, weedChance);
        return something <= 0.0 ? 0.0 : (1.0 - crop) * weedChance / something;
    }

    /** Average growth ticks until something grows, from the chance per growth tick. */
    public static double averageGrowthTicks(double somethingPerGrowthTick) {
        return 1.0 / somethingPerGrowthTick;
    }

    /**
     * The lowest and highest value CropsNH can give one stat of the new crop: the parents' average, rounded down,
     * plus the smallest or largest variation, kept within 1..31.
     */
    public static int[] statRange(int[] parentValues, int[] variations) {
        int sum = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (int value : parentValues) {
            sum += value;
        }
        for (int variation : variations) {
            min = Math.min(min, variation);
            max = Math.max(max, variation);
        }
        int average = sum / parentValues.length;
        return new int[] { clamp(average + min), clamp(average + max) };
    }

    private static int clamp(int stat) {
        return Math.max(Constants.MIN_SEED_STAT, Math.min(Constants.MAX_SEED_STAT, stat));
    }

    /** "57%", or "0.4%" below 1 %. */
    public static String formatPercent(double share) {
        double percent = share * PERCENT;
        if (percent < 1.0) {
            return String.format(Locale.ROOT, "%.1f%%", percent);
        }
        return Math.round(percent) + "%";
    }
}
