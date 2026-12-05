package com.cultivate.cropsnhanalyzer.client;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.cultivate.cropsnhanalyzer.config.LinesConfig;
import com.cultivate.cropsnhanalyzer.config.StyleConfig;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Re-reads the config after it is edited on the in-game options screen. GTNHLib only re-syncs its own config, so
 * without this the edits would not apply until a restart.
 */
public class ConfigChangeHandler {

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!CropsNHAnalyzer.MODID.equals(event.modID)) return;
        try {
            ConfigurationManager.registerConfig(LinesConfig.class);
            ConfigurationManager.registerConfig(StyleConfig.class);
            ConfigurationManager.registerConfig(BreedingConfig.class);
        } catch (ConfigException e) {
            CropsNHAnalyzer.LOG.error("failed to reload the config", e);
        }
    }
}
