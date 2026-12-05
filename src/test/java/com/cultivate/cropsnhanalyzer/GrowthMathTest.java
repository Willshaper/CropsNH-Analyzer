package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

/** Checks the display math against CropsNH's own growth formula and the Desmos growth simulator. */
class GrowthMathTest {

    private static final int MAX_TIER = 16;
    private static final int MAX_STAT = 31;

    @Test
    void breakdownAddsUpToCropsNHScore() {
        for (int liked = 0; liked <= 3; liked++) {
            for (int humidityStep = 0; humidityStep <= 100; humidityStep++) {
                float humidity = humidityStep / 100.0f;
                for (int storage = 0; storage <= 210; storage++) {
                    for (boolean sky : new boolean[] { false, true }) {
                        // water and fertilizer use the same rule, so vary them against each other
                        int fertilizer = 210 - storage;
                        int expected = TileEntityCropSticks
                            .getNutrientsPerCycle(liked, humidity, sky, storage, fertilizer);
                        NutrientBreakdown breakdown = NutrientBreakdown.of(liked, humidity, sky, storage, fertilizer);
                        assertEquals(
                            expected,
                            breakdown.total(),
                            "liked " + liked + " humidity " + humidity + " sky " + sky + " water " + storage);
                    }
                }
            }
        }
    }

    @Test
    void speedPercentMatchesCropsNHGrowthRate() {
        for (int score = 0; score <= 60; score++) {
            for (int tier = 1; tier <= MAX_TIER; tier++) {
                for (int growth = 1; growth <= MAX_STAT; growth++) {
                    int expected = TileEntityCropSticks.getGrowthRate(score, tier, growth);
                    int actual = GrowthMath.baseSpeed(growth) * GrowthMath.speedPercent(score, tier) / 100;
                    assertEquals(expected, actual, "score " + score + " tier " + tier + " growth " + growth);
                }
            }
        }
    }

    @Test
    void nutrientsNeededIsWhereSpeedStopsDropping() {
        for (int tier = 1; tier <= MAX_TIER; tier++) {
            int needed = GrowthMath.nutrientsNeeded(tier);
            assertEquals(100, GrowthMath.speedPercent(needed, tier), "tier " + tier);
            assertEquals(80, GrowthMath.speedPercent(needed - 1, tier), "tier " + tier);
        }
    }

    /**
     * The simulator's default sliders: tier 1, growth 1, no water, fertilizer, sky or biome bonus, 800 points to
     * maturity. It shows 8 points per growth tick and 21m 20s (100 growth ticks).
     */
    @Test
    void matchesDesmosDefaults() {
        int score = NutrientBreakdown.of(0, 0.1f, false, 0, 0)
            .total();
        int points = TileEntityCropSticks.getGrowthRate(score, 1, 1);
        int growthTicks = GrowthMath.growthTicksFor(800, points);

        assertEquals(5, score);
        assertEquals(8, points);
        assertEquals(100, growthTicks);
        assertEquals("21m 20s", GrowthMath.formatDuration(GrowthMath.secondsFor(growthTicks)));
    }

    @Test
    void formatsDurations() {
        assertEquals("0s", GrowthMath.formatDuration(0));
        assertEquals("13s", GrowthMath.formatDuration(GrowthMath.secondsFor(1)));
        assertEquals("1m 0s", GrowthMath.formatDuration(60));
        assertEquals("1h 0m 5s", GrowthMath.formatDuration(3605));
    }

    @Test
    void growthTicksRoundUp() {
        assertEquals(1, GrowthMath.growthTicksFor(1, 31));
        assertEquals(2, GrowthMath.growthTicksFor(32, 31));
        assertEquals(1, GrowthMath.growthTicksFor(31, 31));
    }
}
