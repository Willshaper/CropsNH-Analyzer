package com.cultivate.cropsnhanalyzer;

import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.MAX_WATER_BONUS_AT;

/**
 * How good the water, fertilizer and Weed-EX stored in a crop stick are, for the colors of CropsNH's Soil line.
 *
 * <p>
 * Follows CropsNH 2.0.142: water and fertilizer give a nutrient point per 10 stored (full at 91), fertilizer also picks
 * how the stats of new crops vary (below the medium threshold they can drop, from the high threshold they never do),
 * and Weed-EX only gets used up when it stops a weed or a sickness.
 * </p>
 */
public enum SoilLevel {

    /** Hurts the crop stick: no water, too little fertilizer, no Weed-EX where it's needed. */
    BAD,
    /** Works, but not at its best. */
    OKAY,
    /** As good as it gets. */
    GOOD;

    /** Water: good with the full nutrient bonus, bad when empty. */
    public static SoilLevel water(int water) {
        if (water <= 0) return BAD;
        return NutrientBreakdown.storageBonus(water, MAX_WATER_BONUS_AT) >= NutrientBreakdown.MAX_WATER ? GOOD : OKAY;
    }

    /**
     * Fertilizer, by the stat variation of the crops it parents.
     *
     * @param mediumAt the fertilizer from which new crops stop losing stats (CropsNH's medium breeding threshold)
     * @param highAt   the fertilizer from which new crops can only gain stats (CropsNH's high breeding threshold)
     */
    public static SoilLevel fertilizer(int fertilizer, int mediumAt, int highAt) {
        if (fertilizer >= highAt) return GOOD;
        return fertilizer >= mediumAt ? OKAY : BAD;
    }

    /**
     * Weed-EX: good while there's any left or when the crop stick doesn't need it, bad when it's empty and needed.
     *
     * @param needed whether weeds or sickness can reach the crop stick: true for an empty stick, or a crop next to
     *               one that spreads weeds or is sick (unless its resistance is at the maximum)
     */
    public static SoilLevel weedEx(int weedEx, boolean needed) {
        return weedEx > 0 || !needed ? GOOD : BAD;
    }
}
