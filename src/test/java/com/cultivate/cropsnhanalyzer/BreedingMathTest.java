package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BreedingMathTest {

    private static final double DELTA = 1e-9;

    @Test
    void cropAndWeedChancesPerGrowthTick() {
        // Every attempt plants a crop, one attempt in 3 growth ticks, no weeds.
        assertEquals(1.0 / 3, BreedingMath.somethingPerGrowthTick(1.0, 3, 0.0), DELTA);
        assertEquals(0.0, BreedingMath.weedShare(1.0, 3, 0.0), DELTA);
        // Half the attempts plant a crop (1/6 per tick); weeds 1 in 100 on the other 5/6.
        double something = BreedingMath.somethingPerGrowthTick(0.5, 3, 0.01);
        assertEquals(1.0 / 6 + 5.0 / 6 * 0.01, something, DELTA);
        assertEquals(5.0 / 6 * 0.01 / something, BreedingMath.weedShare(0.5, 3, 0.01), DELTA);
        // Nothing can breed: only weeds grow.
        assertEquals(1.0, BreedingMath.weedShare(0.0, 3, 0.01), DELTA);
        assertEquals(0.0, BreedingMath.weedShare(0.0, 3, 0.0), DELTA);
        assertEquals(6.0, BreedingMath.averageGrowthTicks(1.0 / 6), DELTA);
    }

    /** CropsNH: floor of the average, plus a variation, clamped to 1..31. */
    @Test
    void statRangeMatchesCropsNHVariation() {
        assertArrayEquals(
            new int[] { 19, 22 },
            BreedingMath.statRange(new int[] { 20, 21 }, new int[] { -1, -1, 0, 1, 2 }));
        assertArrayEquals(
            new int[] { 30, 31 },
            BreedingMath.statRange(new int[] { 31, 31 }, new int[] { -1, 0, 0, 4 }));
        assertArrayEquals(new int[] { 1, 1 }, BreedingMath.statRange(new int[] { 1 }, new int[] { -1, 0 }));
        assertArrayEquals(new int[] { 5, 5 }, BreedingMath.statRange(new int[] { 5 }, new int[] { 0 }));
    }

    @Test
    void formatsPercents() {
        assertEquals("57%", BreedingMath.formatPercent(0.5714));
        assertEquals("100%", BreedingMath.formatPercent(1.0));
        assertEquals("0.4%", BreedingMath.formatPercent(0.0042));
        assertEquals("1%", BreedingMath.formatPercent(0.01));
    }
}
