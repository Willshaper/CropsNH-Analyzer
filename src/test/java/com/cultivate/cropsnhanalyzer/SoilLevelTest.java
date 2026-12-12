package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SoilLevelTest {

    /** CropsNH's default medium and high breeding thresholds. */
    private static final int MEDIUM_AT = 50;
    private static final int HIGH_AT = 101;

    @Test
    void waterIsGoodFromTheFullBonus() {
        assertEquals(SoilLevel.BAD, SoilLevel.water(0));
        assertEquals(SoilLevel.OKAY, SoilLevel.water(1));
        assertEquals(SoilLevel.OKAY, SoilLevel.water(90));
        // (91 + 9) / 10 = 10 nutrient points, the most water gives.
        assertEquals(SoilLevel.GOOD, SoilLevel.water(91));
        assertEquals(SoilLevel.GOOD, SoilLevel.water(200));
    }

    @Test
    void fertilizerFollowsTheBreedingThresholds() {
        assertEquals(SoilLevel.BAD, SoilLevel.fertilizer(0, MEDIUM_AT, HIGH_AT));
        assertEquals(SoilLevel.BAD, SoilLevel.fertilizer(49, MEDIUM_AT, HIGH_AT));
        assertEquals(SoilLevel.OKAY, SoilLevel.fertilizer(50, MEDIUM_AT, HIGH_AT));
        // Fertilizer by hand stops at 100.
        assertEquals(SoilLevel.OKAY, SoilLevel.fertilizer(100, MEDIUM_AT, HIGH_AT));
        assertEquals(SoilLevel.GOOD, SoilLevel.fertilizer(101, MEDIUM_AT, HIGH_AT));
        assertEquals(SoilLevel.GOOD, SoilLevel.fertilizer(200, MEDIUM_AT, HIGH_AT));
    }

    @Test
    void weedExIsOnlyBadWhenNeeded() {
        assertEquals(SoilLevel.GOOD, SoilLevel.weedEx(1, true));
        assertEquals(SoilLevel.GOOD, SoilLevel.weedEx(150, false));
        assertEquals(SoilLevel.BAD, SoilLevel.weedEx(0, true));
        // A crop with maximum resistance can't get sick, so it doesn't need any.
        assertEquals(SoilLevel.GOOD, SoilLevel.weedEx(0, false));
    }
}
