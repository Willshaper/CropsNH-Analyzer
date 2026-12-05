package com.cultivate.cropsnhanalyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.cultivate.cropsnhanalyzer.config.LineMode;

class LineModeTest {

    /** Where the "can't grow" warning goes, from the Growth Speed and Time to Mature options. */
    @Test
    void mostVisiblePrefersAlwaysThenShift() {
        assertEquals(LineMode.ALWAYS, LineMode.mostVisible(LineMode.SHIFT, LineMode.ALWAYS));
        assertEquals(LineMode.ALWAYS, LineMode.mostVisible(LineMode.ALWAYS, LineMode.HIDDEN));
        assertEquals(LineMode.SHIFT, LineMode.mostVisible(LineMode.HIDDEN, LineMode.SHIFT));
        assertEquals(LineMode.SHIFT, LineMode.mostVisible(LineMode.SHIFT, LineMode.SHIFT));
        assertEquals(LineMode.HIDDEN, LineMode.mostVisible(LineMode.HIDDEN, LineMode.HIDDEN));
    }
}
