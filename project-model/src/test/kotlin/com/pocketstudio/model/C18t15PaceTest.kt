package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-live-69: what a challenge says of the player's pace. */
class C18t15PaceTest {
    private fun paceOf(vararg ms: Long): Int {
        val c = PadChallenge.make(1, listOf(0), 120.0)!!
        return PadChallenge.score(c, ms.map { PadChallenge.Tap(0, it) }).tendency
    }

    /** Witness: every touch on its beat, no remark. */
    @Test
    fun onTheBeatIsNotSaidTooFast() = assertEquals(0, paceOf(0, 500, 1000, 1500))

    /** A pad touched twice by accident, the others on their beat: not « Un peu trop vite. » */
    @Test
    fun aBouncedTouchIsNotSaidTooFast() = assertEquals(0, paceOf(0, 60, 500, 1000))

    /** The same accident on any of the touches. */
    @Test
    fun aBounceAnywhereIsNotSaidTooFast() {
        assertEquals(0, paceOf(0, 500, 560, 1000))
        assertEquals(0, paceOf(0, 450, 510, 1000))
        assertEquals(0, paceOf(0, 500, 1000, 1060))
    }

    /** A bounce hides neither a rush nor a drag. */
    @Test
    fun aBounceHidesNoOtherPace() {
        assertEquals(-1, paceOf(0, 60, 300, 600))
        assertEquals(1, paceOf(0, 60, 700, 1400))
    }

    /** Touches all far too close are a rush, not bounces. */
    @Test
    fun hammeringIsStillSaidTooFast() {
        assertEquals(-1, paceOf(0, 60, 120, 180))
        assertEquals(-1, paceOf(0, 100, 200, 300))
        assertEquals(-1, paceOf(0, 240, 480, 720))
        assertEquals(-1, paceOf(0, 300, 600, 900))
    }
}
