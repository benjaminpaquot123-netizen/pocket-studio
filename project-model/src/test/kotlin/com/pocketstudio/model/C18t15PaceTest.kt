package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    /** Whole tries by an unsteady hand (up to 40 ms off, every level): on tempo nothing is said, a fifth off tempo is said. */
    @Test
    fun anUnsteadyHandIsJudgedOnItsTempo() {
        val rnd = kotlin.random.Random(15)
        for (level in 1..PadChallenge.LEVELS.size) for (tempo in listOf(1.0, 0.8, 1.2)) {
            val c = PadChallenge.make(level, listOf(0, 1, 2), 120.0)!!
            val wrong = (1..500).count {
                val taps = c.hits.mapIndexed { i, h ->
                    val ms = (h.beat - c.hits.first().beat) * c.beatMs * tempo
                    // The ends on time: they are what the tempo is read from.
                    PadChallenge.Tap(h.pad, (ms + if (i == 0 || i == c.hits.lastIndex) 0.0 else rnd.nextDouble(-40.0, 40.0)).toLong())
                }.sortedBy { it.ms }
                val want = if (tempo < 1) -1 else if (tempo > 1) 1 else 0
                PadChallenge.score(c, taps).tendency != want
            }
            assertTrue("level $level, tempo $tempo: $wrong of 500 misjudged", wrong <= 2)
        }
    }

    /** One bounce anywhere (20 to 55 ms after its touch) in a try on tempo (up to 25 ms off), every level and page: nothing said. */
    @Test
    fun aBounceInAnUnsteadyTryIsNotSaidTooFast() {
        val rnd = kotlin.random.Random(15)
        for (pads in 1..3) for (level in 1..PadChallenge.LEVELS.size) {
            val c = PadChallenge.make(level, (0 until pads).toList(), 120.0)!!
            val wrong = (1..500).count {
                val taps = c.hits.mapIndexed { i, h ->
                    PadChallenge.Tap(h.pad, ((h.beat - c.hits.first().beat) * c.beatMs + if (i == 0) 0.0 else rnd.nextDouble(-25.0, 25.0)).toLong())
                }
                val twice = taps[rnd.nextInt(taps.size - 1)]
                // The try ends on its last awaited touch: the bounce took the place of the last hit.
                val played = (taps + PadChallenge.Tap(twice.pad, twice.ms + rnd.nextLong(20, 56))).sortedBy { it.ms }.take(taps.size)
                PadChallenge.score(c, played).tendency != 0
            }
            assertTrue("$pads pads, level $level: $wrong of 500 misjudged", wrong <= 2)
        }
    }

    /** More touches than hits, bounces among them: scored all the same. */
    @Test
    fun moreTouchesThanHitsAreScored() =
        assertEquals(0, paceAt(5, 120.0, 0 to 0L, 0 to 50L, 1 to 500L, 1 to 550L, 0 to 1000L, 2 to 1500L, 2 to 1625L, 2 to 1750L))
}
