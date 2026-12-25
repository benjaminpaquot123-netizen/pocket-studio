package com.pocketstudio.app.mixer

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * REV-104 (L35): the « charge » warning stayed on when the audio stream stopped, its last load frozen at 90 %.
 * A load is only believed while the audio thread still runs (its callbacks count moves); otherwise it goes out.
 */
class L35CpuWarningTest {
    @Test
    fun theWarningGoesOutWhenTheStreamStops() {
        val watch = CpuBusyWatch()
        assertEquals(true, watch.next(0.9f, callbacks = 100))
        assertEquals(true, watch.next(0.9f, callbacks = 140))
        // The stream stopped: same count, the smoothed load still reads 90 %.
        assertEquals(false, watch.next(0.9f, callbacks = 140))
        // It runs again, still busy: the warning comes back.
        assertEquals(true, watch.next(0.9f, callbacks = 190))
        // The load goes down: off.
        assertEquals(false, watch.next(0.3f, callbacks = 230))
    }
}
