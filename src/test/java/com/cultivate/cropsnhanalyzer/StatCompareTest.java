package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.cultivate.cropsnhanalyzer.StatCompare.Verdict;

class StatCompareTest {

    @Test
    void maxTotalIs93() {
        assertEquals(93, StatCompare.MAX_TOTAL);
        assertEquals(74, StatCompare.total(25, 31, 18));
    }

    @Test
    void higherTotalIsAnUpgradeOnlyWithoutWeeds() {
        assertEquals(Verdict.UPGRADE, StatCompare.verdict(61, 60, false));
        assertEquals(Verdict.SPREADS_WEEDS, StatCompare.verdict(80, 60, true));
        assertEquals(Verdict.SAME, StatCompare.verdict(60, 60, false));
        assertEquals(Verdict.SAME, StatCompare.verdict(60, 60, true));
        assertEquals(Verdict.WORSE, StatCompare.verdict(59, 60, false));
        assertEquals(Verdict.WORSE, StatCompare.verdict(59, 60, true));
    }

    /** The upgrade rule together with the weed rule, for crops with the default threshold of 24. */
    @Test
    void weedSpreadersAreNeverUpgrades() {
        int threshold = 24;
        // 31/31/18 beats 20/20/20 by 20 but spreads weeds; 25/31/25 doesn't (resistance matches growth).
        assertEquals(
            Verdict.SPREADS_WEEDS,
            StatCompare.verdict(StatCompare.total(31, 31, 18), 60, WeedMath.spreadsWeeds(31, 18, threshold)));
        assertEquals(
            Verdict.UPGRADE,
            StatCompare.verdict(StatCompare.total(25, 31, 25), 60, WeedMath.spreadsWeeds(25, 25, threshold)));
        assertEquals(
            Verdict.UPGRADE,
            StatCompare.verdict(StatCompare.total(24, 31, 1), 50, WeedMath.spreadsWeeds(24, 1, threshold)));
    }

    @Test
    void bestNeighborPrefersHigherTotalThenNoWeeds() {
        assertTrue(StatCompare.isBetterNeighbor(61, true, 60, false));
        assertFalse(StatCompare.isBetterNeighbor(59, false, 60, true));
        assertTrue(StatCompare.isBetterNeighbor(60, false, 60, true));
        assertFalse(StatCompare.isBetterNeighbor(60, true, 60, false));
        assertFalse(StatCompare.isBetterNeighbor(60, false, 60, false));
    }
}
