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

    private fun paceAt(level: Int, bpm: Double, vararg taps: Pair<Int, Long>): Int =
        PadChallenge.score(PadChallenge.make(level, listOf(0, 1, 2), bpm)!!, taps.map { (pad, ms) -> PadChallenge.Tap(pad, ms) }).tendency

    /** The roll's own hits are close, on their pad: a bounce on another pad is still one. */
    @Test
    fun aBounceBesideARollIsNotSaidTooFast() {
        for (bounce in listOf(40L, 80L, 110L)) {
            assertEquals("$bounce ms", 0, paceAt(5, 120.0, 0 to 0L, 0 to bounce, 1 to 500L, 0 to 1000L, 2 to 1500L, 2 to 1625L, 2 to 1750L))
        }
    }

    /** A finger that comes back a third of a second later did not bounce: the try is rushed. */
    @Test
    fun aQuickHitIsNoBounce() = assertEquals(-1, paceAt(1, 80.0, 0 to 0L, 0 to 370L, 0 to 900L, 0 to 1500L))

    /** A whole roll, a little unsteady: every touch is a hit, none is a bounce, and nothing is said of the pace. */
    @Test
    fun aWholeRollALittleUnsteadyIsNotSaidTooSlow() {
        for (second in listOf(1560L, 1690L)) {
            val c = PadChallenge.make(5, listOf(0, 1, 2), 120.0)!!
            val taps = listOf(0L, 500L, 1000L, 1500L, second, 1750L, 1875L).mapIndexed { i, ms -> PadChallenge.Tap(c.hits[i].pad, ms) }
            val r = PadChallenge.score(c, taps)
            assertEquals("$second ms", listOf(7, 0, 0), listOf(r.right, r.extra, r.tendency))
        }
    }

    /** The same, all of it too fast: said. */
    @Test
    fun aWholeRollRushedIsStillSaidTooFast() =
        assertEquals(-1, paceAt(5, 120.0, 0 to 0L, 1 to 450L, 0 to 900L, 2 to 1350L, 2 to 1410L, 2 to 1575L, 2 to 1690L))
}
