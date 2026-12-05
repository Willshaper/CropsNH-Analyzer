package com.cultivate.cropsnhanalyzer.config;

import net.minecraft.util.EnumChatFormatting;

/** The color numbers are drawn in. Same names as Minecraft's text colors, plus NONE for the normal text color. */
public enum NumberColor {

    NONE,
    BLACK,
    DARK_BLUE,
    DARK_GREEN,
    DARK_AQUA,
    DARK_RED,
    DARK_PURPLE,
    GOLD,
    GRAY,
    DARK_GRAY,
    BLUE,
    GREEN,
    AQUA,
    RED,
    LIGHT_PURPLE,
    YELLOW,
    WHITE;

    /** The formatting code to put before a number, or an empty string for {@link #NONE}. */
    public String code() {
        return this == NONE ? ""
            : EnumChatFormatting.valueOf(name())
                .toString();
    }
}
