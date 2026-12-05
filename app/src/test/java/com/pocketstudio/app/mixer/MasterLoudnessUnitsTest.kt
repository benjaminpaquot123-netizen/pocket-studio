package com.pocketstudio.app.mixer

import com.pocketstudio.engine.NativeEngine
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * REV-249 (tour 5, seat F b, German at 200 %): « Lautstärke −14,0 · wie Streaming-Musik (−14) » had no unit,
 * nor « TP −1,2 ». The master's numbers say what they are counted in.
 */
class MasterLoudnessUnitsTest {
    private val values = FloatArray(8) { NativeEngine.LOUDNESS_NONE }.also {
        it[NativeEngine.LOUDNESS_SHORT_TERM] = -14f
        it[NativeEngine.LOUDNESS_TRUE_PEAK] = -1.2f
    }

    @Test
    fun theVolumeChipNamesItsUnit() {
        val chip = loudnessChipText(values)
        assertTrue("the chip: $chip", chip.contains("LUFS"))
    }

    @Test
    fun theTruePeakNamesItsUnit() {
        val details = loudnessDetailsText(values)
        assertTrue("the details: $details", details.contains("dBTP"))
    }
}
