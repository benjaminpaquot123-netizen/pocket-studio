package com.pocketstudio.app.remix

import com.pocketstudio.app.analysis.PitchDetector
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone remix (red test, nothing repaired): the tuner, whose screen names the bass, on a bass's low strings. */
class Cherche18RemixAccordeurTest {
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
}
