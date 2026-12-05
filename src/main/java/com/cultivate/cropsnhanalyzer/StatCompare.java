package com.cultivate.cropsnhanalyzer;

import com.gtnewhorizon.cropsnh.reference.Constants;

/** Seed stat totals, and whether a crop is an upgrade over the best crop next to it. */
public final class StatCompare {

    /** Growth, gain and resistance all at their maximum. */
    public static final int MAX_TOTAL = 3 * Constants.MAX_SEED_STAT;

    /** How a crop compares to the best crop next to it. */
    public enum Verdict {
        /** Higher total and it doesn't spread weeds. */
        UPGRADE,
        /** Higher total, but it spreads weeds once grown, so it's never an upgrade. */
        SPREADS_WEEDS,
        SAME,
        WORSE
    }

    private StatCompare() {}

    public static int total(int growth, int gain, int resistance) {
        return growth + gain + resistance;
    }

    /**
     * @param spreadsWeeds whether the crop spreads weeds once grown (growth above its threshold, resistance below
     *                     growth)
     */
    public static Verdict verdict(int total, int bestNeighborTotal, boolean spreadsWeeds) {
        if (total > bestNeighborTotal) {
            return spreadsWeeds ? Verdict.SPREADS_WEEDS : Verdict.UPGRADE;
        }
        return total == bestNeighborTotal ? Verdict.SAME : Verdict.WORSE;
    }

    /**
     * True when a neighbor with these values makes a better comparison than the current best: a higher total, or the
     * same total without spreading weeds.
     */
    public static boolean isBetterNeighbor(int total, boolean spreadsWeeds, int bestTotal, boolean bestSpreadsWeeds) {
        return total > bestTotal || (total == bestTotal && bestSpreadsWeeds && !spreadsWeeds);
    }
}
