package com.cultivate.cropsnhanalyzer.config;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * How the crop stick tooltip looks.
 *
 * <p>
 * GTNHLib turns every field declared here into an option, so keep helpers elsewhere.
 * </p>
 */
@Config(modid = CropsNHAnalyzer.MODID, category = "style")
@Config.LangKey("cropsnhanalyzer.config.style")
@Config.Order(1)
@Config.Comment("Colors, extra details and how crops are compared with their neighbors.")
public class StyleConfig {

    @Config.Order(0)
    @Config.Comment("Color of the numbers in this mod's lines and CropsNH's Stats line. NONE keeps the normal text color. The nutrient score and speed change are always green (enough nutrients) or red (too few).")
    @Config.DefaultEnum("GOLD")
    @Config.Name("Number Color")
    public static NumberColor numberColor = NumberColor.GOLD;

    @Config.Order(1)
    @Config.Comment("Color the growth, gain and resistance numbers in CropsNH's Stats line: the number color, or green at the maximum of 31.")
    @Config.DefaultBoolean(true)
    @Config.Name("Color Stats Line")
    public static boolean colorStatsLine = true;

    @Config.Order(2)
    @Config.Comment("Color the fertilizer, water and Weed-EX numbers in CropsNH's Soil line: green at their best, yellow when they work but could be better, red when they hurt. Water is green from 91 (the full nutrient bonus). Fertilizer is red below 50 (new crops can lose stats) and green from 101 (new crops can only gain stats), following CropsNH's breeding thresholds. Weed-EX is green when there's any or the stick doesn't need it, and red at 0 when the stick can get weeds (an empty stick) or sickness (a crop below resistance 31 next to a crop that spreads weeds, a weed plant or a sick crop).")
    @Config.DefaultBoolean(true)
    @Config.Name("Color Soil Line")
    public static boolean colorSoilLine = true;

    @Config.Order(3)
    @Config.Comment("Turn the growth stat in CropsNH's Stats line red when the crop spreads weeds once grown, even at 31.")
    @Config.DefaultBoolean(true)
    @Config.Name("Red Growth Stat")
    public static boolean redGrowthStat = true;

    @Config.Order(4)
    @Config.Comment("Show each nutrient source against the most it can give, like 14/28 biome, instead of +14 biome.")
    @Config.DefaultBoolean(false)
    @Config.Name("Show Source Maximums")
    public static boolean showSourceMaximums = false;

    @Config.Order(5)
    @Config.Comment("Draw nutrient sources that give nothing (no water, no sky access...) in red.")
    @Config.DefaultBoolean(true)
    @Config.Name("Red Empty Sources")
    public static boolean redEmptySources = true;

    @Config.Order(6)
    @Config.Comment("Add the number of growth ticks to the times, like 26s (2 growth ticks).")
    @Config.DefaultBoolean(false)
    @Config.Name("Show Growth Ticks")
    public static boolean showGrowthTicks = false;

    @Config.Order(7)
    @Config.Comment("Compare a crop only with neighbors of the same crop. When every scanned neighbor is another crop (breeding spruce and getting oak), the Total line says incorrect species instead of upgrade. Leave off when crossbreeding for new crops.")
    @Config.DefaultBoolean(false)
    @Config.Name("Same Species Only")
    public static boolean sameSpeciesOnly = false;
}
