package com.pocketstudio.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** Lot C18T-10, C18-remix-32: the tuner, whose screen names the bass, reads a bass's low strings. */
class C18t10AccordeurTest {
    private fun string(hz: Double) = FloatArray(4096) { i ->
        val t = 2 * PI * hz * i / 48_000
        (0.3 * (sin(t) + 0.5 * sin(2 * t) + 0.3 * sin(3 * t))).toFloat()
    }

    @Test
    fun theTunerReadsABasssFourStrings() {
        // E1, A1, D2, G2: a four-string bass in standard tuning.
        val read = listOf(41.20, 55.0, 73.42, 98.0).map { PitchDetector.detect(string(it), 48_000)?.midi }
        assertEquals(listOf<Int?>(28, 33, 38, 43), read)
    }

    /** A string slack or tight by a third of a tone, as before it is tuned, is still read as its note. */
    @Test
    fun aBassOutOfTuneIsReadToo() {
        val read = listOf(41.20 * 0.98, 41.20 * 1.02, 55.0 * 0.98, 55.0 * 1.02).map { PitchDetector.detect(string(it), 48_000)?.midi }
        assertEquals(listOf<Int?>(28, 28, 33, 33), read)
    }
}
