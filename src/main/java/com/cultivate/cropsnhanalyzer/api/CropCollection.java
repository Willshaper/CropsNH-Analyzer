package com.cultivate.cropsnhanalyzer.api;

import java.util.function.Predicate;
import java.util.function.Supplier;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.gtnewhorizon.cropsnh.api.ICropCard;

/**
 * A crop collection kept by another mod, such as Crop Journal, so the tooltip can mark crops that aren't in it yet.
 * Optional both ways: the Analyzer works without one, and a collection mod finds this class by reflection.
 */
public final class CropCollection {

    private static String name;
    private static Predicate<String> missing;
    private static Supplier<String> addKey;

    private CropCollection() {}

    /**
     * @param collectionName the collection's name for the tooltip, such as "Crop Journal"
     * @param isMissing      takes a CropsNH crop id, true when that crop isn't in the collection
     * @param addKeyName     the name of the key that adds the crop looked at, or null while it is unbound
     */
    public static void register(String collectionName, Predicate<String> isMissing, Supplier<String> addKeyName) {
        name = collectionName;
        missing = isMissing;
        addKey = addKeyName;
        CropsNHAnalyzer.LOG.info("marking crops missing from {}", collectionName);
    }

    public static boolean isActive() {
        return missing != null;
    }

    /** True when a collection is registered and the crop isn't in it. */
    public static boolean isMissing(ICropCard card) {
        if (missing == null || card == null) return false;
        try {
            return missing.test(card.getId());
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static String name() {
        return name;
    }

    /** The add key's name, or null when there is none. */
    public static String addKey() {
        try {
            return addKey == null ? null : addKey.get();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
