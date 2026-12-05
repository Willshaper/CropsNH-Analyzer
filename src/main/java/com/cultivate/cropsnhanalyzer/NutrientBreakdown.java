package com.cultivate.cropsnhanalyzer;

import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.BASE_NUTRIENT_VALUE;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.HIGH_HUMIDITY_BONUS;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.HIGH_HUMIDITY_THRESHOLD;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.LIKED_BIOME_BONUS;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.LOW_HUMIDITY_THRESHOLD;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.MAX_FERTILIZER_BONUS_AT;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.MAX_LIKED_BIOME_TAG_COUNT;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.MAX_WATER_BONUS_AT;
import static com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks.SKY_ACCESS_BONUS;

/**
 * The parts of a crop stick's nutrient score, for the Sources line.
 *
 * <p>
 * Mirrors {@code TileEntityCropSticks.getNutrientsPerCycle} (CropsNH 2.0.142), which only returns the sum. The
 * tooltip's headline numbers come from CropsNH's own methods; the tests check that these parts add up to them.
 * </p>
 */
public final class NutrientBreakdown {

    /** Storage points per nutrient point, for water and fertilizer (rounded up). */
    private static final int STORAGE_PER_NUTRIENT = 10;

    /** The most each source can give. */
    public static final int MAX_WATER = storageBonus(MAX_WATER_BONUS_AT, MAX_WATER_BONUS_AT);
    public static final int MAX_FERTILIZER = storageBonus(MAX_FERTILIZER_BONUS_AT, MAX_FERTILIZER_BONUS_AT);
    public static final int MAX_SKY_ACCESS = SKY_ACCESS_BONUS;
    public static final int MAX_BIOME = Math.max(MAX_LIKED_BIOME_TAG_COUNT * LIKED_BIOME_BONUS, HIGH_HUMIDITY_BONUS);

    public final int base;
    public final int water;
    public final int fertilizer;
    public final int skyAccess;
    /** Bonus from the crop's liked biome tags found in the biome. */
    public final int likedTags;
    /** Bonus from the biome's humidity (rainfall). Only the larger of this and {@link #likedTags} counts. */
    public final int humidity;

    private NutrientBreakdown(int water, int fertilizer, int skyAccess, int likedTags, int humidity) {
        this.base = BASE_NUTRIENT_VALUE;
        this.water = water;
        this.fertilizer = fertilizer;
        this.skyAccess = skyAccess;
        this.likedTags = likedTags;
        this.humidity = humidity;
    }

    /**
     * @param likedTagCount     how many of the crop's liked biome tags the biome has
     * @param biomeHumidity     the biome's rainfall
     * @param canSeeSky         whether the block above the crop stick can see the sky
     * @param waterStorage      water stored in the crop stick
     * @param fertilizerStorage fertilizer stored in the crop stick
     */
    public static NutrientBreakdown of(int likedTagCount, float biomeHumidity, boolean canSeeSky, int waterStorage,
        int fertilizerStorage) {
        int water = storageBonus(waterStorage, MAX_WATER_BONUS_AT);
        int fertilizer = storageBonus(fertilizerStorage, MAX_FERTILIZER_BONUS_AT);
        int skyAccess = canSeeSky ? SKY_ACCESS_BONUS : 0;
        int likedTags = Math.min(MAX_LIKED_BIOME_TAG_COUNT, likedTagCount) * LIKED_BIOME_BONUS;
        float humidityRatio = (biomeHumidity - LOW_HUMIDITY_THRESHOLD)
            / (HIGH_HUMIDITY_THRESHOLD - LOW_HUMIDITY_THRESHOLD);
        int humidity = (int) (Math.max(0.0f, Math.min(1.0f, humidityRatio)) * HIGH_HUMIDITY_BONUS);
        return new NutrientBreakdown(water, fertilizer, skyAccess, likedTags, humidity);
    }

    private static int storageBonus(int storage, int maxBonusAt) {
        return (Math.min(maxBonusAt, storage) + STORAGE_PER_NUTRIENT - 1) / STORAGE_PER_NUTRIENT;
    }

    /** The biome part of the score: liked tags or humidity, whichever is larger. */
    public int biome() {
        return Math.max(this.likedTags, this.humidity);
    }

    /** True when the biome part comes from the biome's humidity rather than liked tags. */
    public boolean isBiomeFromHumidity() {
        return this.humidity > this.likedTags;
    }

    public int total() {
        return this.base + this.water + this.fertilizer + this.skyAccess + this.biome();
    }
}
