package com.pocketstudio.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** C18T-AILLEURS, point 10d: the tuner on a low A whose octave rings louder than the note itself (a small guitar, a phone's microphone). */
class C18tAilleursTunerTest {
    private fun heard(low: Double, octave: Double): Int? = PitchDetector.detect(
        FloatArray(4096) { i -> val t = 2 * PI * 110 * i / 48_000; (0.3 * (low * sin(t) + octave * sin(2 * t))).toFloat() }, 48_000,
    )?.midi

    @Test
    fun aLowNoteWithALoudOctaveIsStillThatNote() = assertEquals("A2 (110 Hz)", 45, heard(0.2, 1.0))

    @Test
    fun controlALowNoteWithASoftOctaveIsThatNote() = assertEquals("A2 (110 Hz)", 45, heard(1.0, 0.5))
}
