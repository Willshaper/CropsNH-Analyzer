package com.cultivate.cropsnhanalyzer.client;

import net.minecraft.client.gui.GuiScreen;

import com.cultivate.cropsnhanalyzer.CropsNHAnalyzer;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiConfig;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiFactory;

/** Adds a Config button for CropsNH Analyzer to the mod list. */
public class ConfigGuiFactory implements SimpleGuiFactory {

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigScreen.class;
    }

    public static class ConfigScreen extends SimpleGuiConfig {

        public ConfigScreen(GuiScreen parent) throws ConfigException {
            // One button per category: Tooltip Lines and Tooltip Style.
            super(parent, CropsNHAnalyzer.MODID, "CropsNH Analyzer");
        }
    }
}
