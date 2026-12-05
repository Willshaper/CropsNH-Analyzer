package com.cultivate.cropsnhanalyzer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

/** The key that turns the breeding prediction on and off (unbound until set in Controls). */
public class KeyHandler {

    private final KeyBinding toggleBreeding = new KeyBinding(
        "key.cropsnhanalyzer.toggleBreeding",
        Keyboard.KEY_NONE,
        "key.categories.cropsnhanalyzer");

    public KeyHandler() {
        ClientRegistry.registerKeyBinding(this.toggleBreeding);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!this.toggleBreeding.isPressed()) return;
        BreedingConfig.showBreeding = !BreedingConfig.showBreeding;
        ConfigurationManager.save(BreedingConfig.class);
        Minecraft.getMinecraft().ingameGUI.func_110326_a(
            StatCollector.translateToLocal(
                BreedingConfig.showBreeding ? "cropsnhanalyzer.breeding.toggledOn"
                    : "cropsnhanalyzer.breeding.toggledOff"),
            false);
    }
}
