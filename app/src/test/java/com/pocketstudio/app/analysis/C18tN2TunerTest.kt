package com.pocketstudio.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** C18T-N2, point 10d: the tuner on a low A whose octave rings louder than the note itself (a small guitar, a phone's microphone). */
class C18tN2TunerTest {
    private fun heard(low: Double, octave: Double): Int? = PitchDetector.detect(
        FloatArray(4096) { i -> val t = 2 * PI * 110 * i / 48_000; (0.3 * (low * sin(t) + octave * sin(2 * t))).toFloat() }, 48_000,
    )?.midi

    @Test
    fun aLowNoteWithALoudOctaveIsStillThatNote() = assertEquals("A2 (110 Hz)", 45, heard(0.2, 1.0))

    @Test
    fun controlALowNoteWithASoftOctaveIsThatNote() = assertEquals("A2 (110 Hz)", 45, heard(1.0, 0.5))

    /** Louder and softer octaves, on the low strings of a bass and of a guitar. */
    @Test
    fun theLowStringsWithALoudOctaveKeepTheirNote() {
        val strings = listOf(41.20 to 28, 55.0 to 33, 73.42 to 38, 82.41 to 40, 110.0 to 45, 146.83 to 50)
        strings.forEach { (hz, midi) ->
            listOf(0.2, 0.3, 0.5).forEach { low -> assertEquals("$hz Hz, its own sound at $low", midi, tone(hz, listOf(low, 1.0, 0.2 * low, 0.3))) }
        }
    }

    /** From a low string to a high voice, plain or bright, a little noise on it: no note is said an octave too low. */
    @Test
    fun controlNoNoteFallsAnOctave() {
        val voices = listOf(listOf(1.0), listOf(1.0, 0.5, 0.3), listOf(1.0, 0.7, 0.6, 0.5, 0.4, 0.3), listOf(0.6, 1.0, 0.5, 0.4))
        for (midi in 28..89) for (off in listOf(-0.4, -0.2, 0.0, 0.1, 0.3)) voices.forEach { v ->
            val hz = 440.0 * Math.pow(2.0, (midi + off - 69) / 12)
            assertEquals("$hz Hz, $v", midi, tone(hz, v, noise = 0.03))
        }
    }

    /** An amplifier's hum under the string (50 Hz mains and its octave), a tenth as loud: the note stays the string's. */
    @Test
    fun aMainsHumUnderANoteDoesNotLowerIt() {
        listOf(Triple(196.0, 100.0, 55), Triple(98.0, 50.0, 43), Triple(110.0, 50.0, 45)).forEach { (hz, hum, midi) ->
            listOf(listOf(1.0), listOf(1.0, 0.5, 0.3)).forEach { v ->
                val heard = PitchDetector.detect(FloatArray(4096) { i ->
                    val t = 2 * PI * i / 48_000
                    (0.2 * (v.withIndex().sumOf { (k, a) -> a * sin((k + 1) * hz * t + 0.4 * k) } + 0.1 * sin(hum * t + 1))).toFloat()
                }, 48_000)?.midi
                assertEquals("$hz Hz, $v, a hum at $hum Hz", midi, heard)
            }
        }
    }

    private fun tone(hz: Double, partials: List<Double>, noise: Double = 0.0): Int? {
        val chance = java.util.Random(7)
        return PitchDetector.detect(FloatArray(4096) { i ->
            val t = 2 * PI * hz * i / 48_000
            (0.2 * (partials.withIndex().sumOf { (k, a) -> a * sin((k + 1) * t + 0.4 * k) } + noise * chance.nextGaussian())).toFloat()
        }, 48_000)?.midi
    }
}
