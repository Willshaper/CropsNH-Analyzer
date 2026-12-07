package com.cultivate.cropsnhanalyzer.config;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * What the tooltip of an empty cross crop stick shows: which crops can come out of it, with their chances.
 *
 * <p>
 * GTNHLib turns every field declared here into an option, so keep helpers elsewhere.
 * </p>
 */
@Config(modid = CropsNHAnalyzer.MODID, category = "breeding")
@Config.LangKey("cropsnhanalyzer.config.breeding")
@Config.Order(2)
@Config.Comment("What an empty cross crop stick shows: the crops that can come out of it, with their chances. The Toggle Breeding Prediction key (Controls) turns it on and off.")
public class BreedingConfig {

    @Config.Order(0)
    @Config.Comment("Show the breeding prediction on empty cross crop sticks.")
    @Config.DefaultBoolean(true)
    @Config.Name("Breeding Prediction")
    public static boolean showBreeding = true;

    @Config.Order(1)
    @Config.Comment("The average time until a new crop grows on the cross crop stick, and the chance of weeds while the stick has no Weed-EX.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Time to New Crop")
    public static LineMode breedingTime = LineMode.ALWAYS;

    @Config.Order(2)
    @Config.Comment("Each crop that can come out, with the chance that it's the one that grows.")
    @Config.DefaultEnum("ALWAYS")
    @Config.Name("Possible Crops")
    public static LineMode breedingOutcomes = LineMode.ALWAYS;

    @Config.Order(3)
    @Config.Comment("Crops the parents could make but can't here, grouped by what's missing: the topsoil first, then the sub-soil block, the light level, or only in the Crop Breeder.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Blocked Crops")
    public static LineMode breedingBlocked = LineMode.SHIFT;

    @Config.Order(4)
    @Config.Comment("Neighbors that aren't grown far enough yet to breed or spread.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("Parents Not Ready")
    public static LineMode breedingNotReady = LineMode.SHIFT;

    @Config.Order(5)
    @Config.Comment("The stat range of the crops listed under Possible Crops; one line when they all get the same. Only shows when all the parents are scanned.")
    @Config.DefaultEnum("SHIFT")
    @Config.Name("New Crop Stats")
    public static LineMode breedingStats = LineMode.SHIFT;

    @Config.Order(6)
    @Config.Comment("The most lines in Possible Crops and in Blocked Crops, highest chance first. The rest are summed up in one line.")
    @Config.DefaultInt(3)
    @Config.RangeInt(min = 1, max = 20)
    @Config.Name("Max Crops Shown")
    public static int maxEntries = 3;

    @Config.Order(7)
    @Config.Comment("Leave out the topsoil and sub-soil blocks that are already in place, so only what's missing shows. A crop that can grow then shows nothing in brackets.")
    @Config.DefaultBoolean(true)
    @Config.Name("Hide What's In Place")
    public static boolean hidePresent = true;

    @Config.Order(8)
    @Config.Comment("Put in front of the topsoil a crop needs, like \"T: Farmland\". Leave empty for none.")
    @Config.DefaultString("T")
    @Config.Name("Topsoil Label")
    public static String topsoilLabel = "T";

    @Config.Order(9)
    @Config.Comment("Put in front of the block a crop needs under its soil (sub-soil), like \"B: Iron\". Leave empty for none.")
    @Config.DefaultString("B")
    @Config.Name("Sub-soil Label")
    public static String subSoilLabel = "B";

    @Config.Order(10)
    @Config.Comment("With a crop collection mod such as Crop Journal: crops that aren't in the collection yet are marked new, and the time line says how many of the new crops would be new for you.")
    @Config.DefaultBoolean(true)
    @Config.Name("Mark New Crops")
    public static boolean markNewCrops = true;

    @Config.Order(11)
    @Config.Comment("With Mark New Crops: possible crops that would be new for you still get a line past Max Crops Shown, up to this many more. 0 sums them up with the rest.")
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 20)
    @Config.Name("Max New Crops Shown")
    public static int maxNewEntries = 5;
}
