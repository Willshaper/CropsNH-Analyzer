package com.cultivate.cropsnhanalyzer.config;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Which lines the crop stick tooltip shows, and when: ALWAYS, SHIFT (only while Waila's "Expand Tooltip" key is held,
 * Shift by default) or HIDDEN. Lines for the stats, growth speed and times only show for scanned seeds.
 *
 * <p>
 * GTNHLib turns every field declared here into an option, so keep helpers elsewhere.
 * </p>
 */
@Config(modid = CropsNHAnalyzer.MODID, category = "lines")
@Config.LangKey("cropsnhanalyzer.config.lines")
@Config.Order(0)
@Config.Comment("Which lines the tooltip shows: ALWAYS, SHIFT (only while Waila's Expand Tooltip key is held) or HIDDEN.")
public class LinesConfig {

    @Config.Order(0)
    @Config.Comment("Growth + gain + resistance (93 at most), against the best scanned crop on the 4 sides, the crops CropsNH breeds from. Says upgrade only when the total is higher and the crop doesn't spread weeds.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Stat Total")
    public static LineMode statTotal = LineMode.ALWAYS;

    @Config.Order(1)
    @Config.Comment("Growth, gain and resistance each against the best scanned crop on the 4 sides.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Neighbor Comparison")
    public static LineMode neighborComparison = LineMode.SHIFT;

    @Config.Order(2)
    @Config.Comment("Nutrient score against what the crop's tier needs, and how much faster or slower that makes it grow.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Nutrients")
    public static LineMode nutrients = LineMode.SHIFT;

    @Config.Order(3)
    @Config.Comment("Growth points the crop gains per growth tick (one every 12.8 s). A crop with too few nutrients to grow gets a warning instead, shown with this line or Time to Mature, whichever shows more.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Growth Speed")
    public static LineMode growthSpeed = LineMode.SHIFT;

    @Config.Order(4)
    @Config.Comment("Time left until the crop is fully grown. Shares a line with Growth Speed when both show in the same view.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Time to Mature")
    public static LineMode timeToMature = LineMode.ALWAYS;

    @Config.Order(5)
    @Config.Comment("Warning when the crop spreads weeds once grown (growth above 24, 8 for Necrobloom, with resistance below growth), with the chance per growth tick once it is.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Weed Warning")
    public static LineMode weedWarning = LineMode.ALWAYS;

    @Config.Order(6)
    @Config.Comment("Where the nutrients come from: base, water, fertilizer, sky access and biome.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Nutrient Sources")
    public static LineMode nutrientSources = LineMode.SHIFT;

    @Config.Order(7)
    @Config.Comment("The biome tags the crop likes, the ones this biome has in green.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Liked Biomes")
    public static LineMode likedBiomes = LineMode.SHIFT;

    @Config.Order(8)
    @Config.Comment("Time a full growth takes from planting at the current speed.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Full Growth Time")
    public static LineMode fullGrowth = LineMode.SHIFT;

    @Config.Order(9)
    @Config.Comment("With a crop collection mod such as Crop Journal: a line on planted crops that aren't in the collection yet, with the key that adds them. Without one, the line never shows.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Not in Collection")
    public static LineMode notCollected = LineMode.ALWAYS;
}
