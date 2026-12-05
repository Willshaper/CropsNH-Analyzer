package com.cultivate.cropsnhanalyzer.waila;

import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

import mcp.mobius.waila.api.IWailaRegistrar;

/** Called by Waila (through the IMC message sent in init) to register the crop stick provider. */
public final class WailaPlugin {

    private WailaPlugin() {}

    public static void register(IWailaRegistrar registrar) {
        registrar.registerBodyProvider(new CropGrowthProvider(), TileEntityCropSticks.class);
    }
}
