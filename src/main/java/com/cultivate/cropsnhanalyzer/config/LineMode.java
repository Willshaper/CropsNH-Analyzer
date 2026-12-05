package com.cultivate.cropsnhanalyzer.config;

/** Where a tooltip line shows. Declared from the most to the least visible. */
public enum LineMode {

    /** Always in the tooltip. */
    ALWAYS,
    /** Only while Waila's "Expand Tooltip" key (Shift by default) is held. */
    SHIFT,
    /** Never. */
    HIDDEN;

    /** The more visible of two modes: ALWAYS over SHIFT over HIDDEN. */
    public static LineMode mostVisible(LineMode first, LineMode second) {
        return first.compareTo(second) <= 0 ? first : second;
    }
}
