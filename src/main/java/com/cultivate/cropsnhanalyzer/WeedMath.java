package com.cultivate.cropsnhanalyzer;

/**
 * When a crop spreads weeds, and how often. Mirrors {@code CropCard.spreadsWeeds} and the weed roll in
 * {@code TileEntityCropSticks.onGrowthTick} (CropsNH 2.0.142).
 *
 * <p>
 * A mature crop whose growth stat is above its card's threshold (24 for most crops) and whose resistance is below its
 * growth rolls every growth tick to spread weeds to one random side: it can infect the crop next to it, plant a weed
 * on an empty crop stick, or grow tall grass on grass or dirt.
 * </p>
 */
public final class WeedMath {

    /** CropsNH spreads weeds when {@code rand(weedSpreadChance) - growth <= 2}. */
    private static final int ROLL_SLACK = 2;
    private static final int PERCENT = 100;

    private WeedMath() {}

    /**
     * True when a crop with these stats spreads weeds once it is mature.
     *
     * @param threshold the card's {@code startsSpreadingWeedsAt()}: growth has to be above it
     */
    public static boolean spreadsWeeds(int growth, int resistance, int threshold) {
        return resistance < growth && growth > threshold;
    }

    /**
     * The chance, in whole percent, that a mature weed-spreading crop spreads weeds on a growth tick.
     *
     * @param spreadChanceSetting CropsNH's "Weed Spread Chance" setting (50 by default)
     */
    public static int spreadChancePercent(int growth, int spreadChanceSetting) {
        int winningRolls = Math.min(spreadChanceSetting, growth + ROLL_SLACK + 1);
        return Math.max(1, Math.round((float) winningRolls * PERCENT / spreadChanceSetting));
    }
}
