package com.cultivate.cropsnhanalyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.cultivate.cropsnhanalyzer.client.ConfigChangeHandler;
import com.cultivate.cropsnhanalyzer.client.KeyHandler;
import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.cultivate.cropsnhanalyzer.config.LinesConfig;
import com.cultivate.cropsnhanalyzer.config.StyleConfig;
import com.cultivate.cropsnhanalyzer.waila.WailaPlugin;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * CropsNH Analyzer: adds growth stats for CropsNH crop sticks to the Waila tooltip.
 *
 * <p>
 * Everything is worked out on the client from what CropsNH already sends to Waila, so the mod is only needed on the
 * client. {@code acceptableRemoteVersions = "*"} lets clients join servers with or without it.
 * </p>
 */
@Mod(
    modid = CropsNHAnalyzer.MODID,
    name = "CropsNH Analyzer",
    version = Tags.VERSION,
    dependencies = "required-after:cropsnh;required-after:Waila;required-after:gtnhlib",
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*",
    guiFactory = "com.cultivate.cropsnhanalyzer.client.ConfigGuiFactory")
public class CropsNHAnalyzer {

    public static final String MODID = "cropsnhanalyzer";
    public static final Logger LOG = LogManager.getLogger("CropsNH Analyzer");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(LinesConfig.class);
            ConfigurationManager.registerConfig(StyleConfig.class);
            ConfigurationManager.registerConfig(BreedingConfig.class);
        } catch (ConfigException e) {
            LOG.error("failed to register the config, using defaults", e);
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // CropsNH registers its own Waila provider in init too. Running after it (required-after) puts this message,
        // and so these lines, after CropsNH's lines.
        FMLInterModComms.sendMessage("Waila", "register", WailaPlugin.class.getName() + ".register");
        if (event.getSide()
            .isClient()) {
            FMLCommonHandler.instance()
                .bus()
                .register(new ConfigChangeHandler());
            FMLCommonHandler.instance()
                .bus()
                .register(new KeyHandler());
        }
    }
}
