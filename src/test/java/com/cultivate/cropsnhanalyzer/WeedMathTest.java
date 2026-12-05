package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.gtnewhorizon.cropsnh.reference.Constants;

class WeedMathTest {

    private static final int DEFAULT_THRESHOLD = Constants.SPREAD_WEED_WHEN_GROWTH_AT_DEFAULT;
    private static final int NECROBLOOM_THRESHOLD = 8;
    private static final int DEFAULT_SPREAD_CHANCE = 50;

    @Test
    void spreadsOnlyAboveThresholdWithResistanceBelowGrowth() {
        assertEquals(24, DEFAULT_THRESHOLD);
        assertFalse(WeedMath.spreadsWeeds(24, 0, DEFAULT_THRESHOLD));
        assertTrue(WeedMath.spreadsWeeds(25, 24, DEFAULT_THRESHOLD));
        assertFalse(WeedMath.spreadsWeeds(25, 25, DEFAULT_THRESHOLD));
        assertTrue(WeedMath.spreadsWeeds(Constants.MAX_SEED_STAT, 30, DEFAULT_THRESHOLD));
        assertFalse(WeedMath.spreadsWeeds(8, 0, NECROBLOOM_THRESHOLD));
        assertTrue(WeedMath.spreadsWeeds(9, 8, NECROBLOOM_THRESHOLD));
    }

    @Test
    void chanceAtDefaultSetting() {
        // rand(50) - 25 <= 2 wins on 0..27: 28 of 50 rolls.
        assertEquals(56, WeedMath.spreadChancePercent(25, DEFAULT_SPREAD_CHANCE));
        assertEquals(68, WeedMath.spreadChancePercent(31, DEFAULT_SPREAD_CHANCE));
    }

    /** Counts CropsNH's winning rolls {@code rand(setting) - growth <= 2} for every growth stat and a few settings. */
    @Test
    void chanceMatchesCountedRolls() {
        for (int setting : new int[] { 2, 10, 33, 50, 100, 1000 }) {
            for (int growth = 0; growth <= Constants.MAX_SEED_STAT; growth++) {
                int wins = 0;
                for (int roll = 0; roll < setting; roll++) {
                    if (roll - growth <= 2) wins++;
                }
                int expected = Math.max(1, Math.round((float) wins * 100 / setting));
                assertEquals(
                    expected,
                    WeedMath.spreadChancePercent(growth, setting),
                    "growth " + growth + ", setting " + setting);
            }
        }
    }
}
