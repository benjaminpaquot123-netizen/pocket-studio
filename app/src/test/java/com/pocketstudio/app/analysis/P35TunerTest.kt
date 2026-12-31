package com.pocketstudio.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** S-10-3 and S-n2-2: a mains hum is no note, and the octave is the right one with a weak low partial or a stray low sound. */
class P35TunerTest {
    /** Partials of [hz] from the first, [level] loud, with a hum of [humLevel] times it at [hum] Hz and a little noise. */
    private fun heard(hz: Double, partials: List<Double>, level: Double = 0.2, hum: Double = 0.0, humLevel: Double = 0.0, noise: Double = 0.01): Int? {
        val chance = java.util.Random(7)
        return PitchDetector.detect(FloatArray(4096) { i ->
            val t = 2 * PI * i / 48_000
            (level * (partials.withIndex().sumOf { (k, a) -> a * sin((k + 1) * hz * t + 0.4 * k) } +
                humLevel * sin(hum * t + 1) + noise * chance.nextGaussian())).toFloat()
        }, 48_000)?.midi
    }

    @Test fun aMainsHumAloneIsNoNote() {
        for (hum in listOf(49.9, 50.0, 50.1, 59.95, 60.0, 100.0, 120.0)) {
            assertNull("$hum Hz", heard(hum, listOf(1.0, 0.3, 0.2), level = 0.01))
            assertNull("$hum Hz, alone", heard(hum, listOf(1.0), level = 0.01))
        }
    }

    @Test fun aNotePlayedNearTheMainsIsStillRead() {
        assertEquals("G1, soft", 31, heard(49.0, listOf(1.0, 0.5, 0.3), level = 0.01))
        assertEquals("B1, soft", 35, heard(61.74, listOf(1.0, 0.5, 0.3), level = 0.01))
        assertEquals("G1 a little sharp, played", 31, heard(50.0, listOf(1.0, 0.5, 0.3)))
    }

    @Test fun aNoteWithAWeakLowPartialIsNotSaidAnOctaveUp() {
        for ((hz, midi) in listOf(41.2 to 28, 49.0 to 31, 55.0 to 33, 73.42 to 38, 82.41 to 40, 110.0 to 45, 146.83 to 50, 196.0 to 55))
            for (low in listOf(0.1, 0.15, 0.2, 0.25, 0.3)) {
                assertEquals("$hz Hz, first partial $low", midi, heard(hz, listOf(low, 1.0)))
                assertEquals("$hz Hz, first partial $low, others", midi, heard(hz, listOf(low, 1.0, 0.2, 0.5)))
            }
    }

    @Test fun aStrayLowSoundDoesNotLowerTheNote() {
        for ((hz, midi) in listOf(82.41 to 40, 98.0 to 43, 110.0 to 45, 146.83 to 50, 196.0 to 55, 246.94 to 59, 329.63 to 64))
            for (hum in listOf(50.0, 60.0, 100.0)) for (level in listOf(0.1, 0.2, 0.25, 0.3)) if (hum < hz * 0.9)
                assertEquals("$hz Hz over a hum at $hum Hz, $level", midi, heard(hz, listOf(1.0, 0.5, 0.3), hum = hum, humLevel = level))
    }
}
