package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** P-20, C18-live-69: « Le défi ne me dit « trop vite » que si je joue trop vite. » */
class P20PaceTest {
    private fun tendency(c: PadChallenge.Challenge, taps: List<PadChallenge.Tap>) = PadChallenge.score(c, taps.sortedBy { it.ms }).tendency

    private fun made(level: Int, bpm: Double) = PadChallenge.make(level, listOf(0, 1, 2), bpm)!!

    private fun played(c: PadChallenge.Challenge, speed: Double = 1.0) = c.hits.map { PadChallenge.Tap(it.pad, Math.round(it.beat * c.beatMs / speed)) }

    /** What the app scores: the try ends with its last awaited touch, so a bounce costs the rhythm its last hit. */
    private fun tried(c: PadChallenge.Challenge, taps: List<PadChallenge.Tap>) = tendency(c, taps.sortedBy { it.ms }.take(c.hits.size))

    /** A bounce of the finger up to 115 ms (the 62 ms of the seat among them), on any note of any level played in time, one pad or three. */
    @Test
    fun aBounceOnAnyNoteOfAnyLevelIsNotSaidTooFast() {
        val wrong = ArrayList<String>()
        for (pads in 1..3) for (level in 1..PadChallenge.LEVELS.size) for (bpm in listOf(80.0, 100.0, 120.0)) {
            val c = PadChallenge.make(level, (0 until pads).toList(), bpm) ?: continue
            val good = played(c)
            for (i in good.indices) for (bounce in listOf(56L, 62L, 80L, 100L, 115L)) {
                // Nearer than half the written gap to the next touch of that pad: a bounce for anyone.
                val next = good.filter { it.pad == good[i].pad && it.ms > good[i].ms }.minOfOrNull { it.ms - good[i].ms } ?: Long.MAX_VALUE
                if (bounce * 2 >= next) continue
                val said = tried(c, good + PadChallenge.Tap(good[i].pad, good[i].ms + bounce))
                if (said != 0) wrong += "$pads pads, level $level, $bpm BPM, note $i, $bounce ms: $said"
            }
        }
        assertEquals("${wrong.size} tries said out of time", emptyList<String>(), wrong)
    }

    /** The roll's own fast notes (125 ms apart at 120 BPM) are played, not taken for bounces. */
    @Test
    fun aRealFastRollIsWholeAndInTime() {
        for (level in 5..6) for (bpm in listOf(80.0, 120.0)) {
            val c = made(level, bpm)
            val r = PadChallenge.score(c, played(c))
            assertEquals("level $level, $bpm BPM", r.total, r.right)
            assertEquals("level $level, $bpm BPM", 0, r.extra)
            assertEquals("level $level, $bpm BPM", 0, r.tendency)
        }
    }

    /** Witness: a try played much too fast is still said so, at any level, one pad or three, a bounce in it or not. */
    @Test
    fun aRushedTryIsStillSaid() {
        for (pads in 1..3) for (level in 1..PadChallenge.LEVELS.size) for (bpm in listOf(80.0, 100.0, 120.0)) {
            val c = PadChallenge.make(level, (0 until pads).toList(), bpm) ?: continue
            assertEquals("$pads pads, level $level, $bpm BPM", -1, tried(c, played(c, speed = 1.6)))
        }
        val c = made(1, 100.0)
        val fast = played(c, speed = 1.6)
        assertEquals(-1, tried(c, fast + PadChallenge.Tap(fast[1].pad, fast[1].ms + 62)))
    }

    /** The hits before the roll in time, the whole roll squeezed (103 ms for 188): no touch of it is a bounce. */
    @Test
    fun aSqueezedRollIsStillSaidTooFast() {
        for (pads in 1..3) for ((bpm, gap) in listOf(80.0 to 103L, 100.0 to 80L, 100.0 to 95L)) {
            val c = PadChallenge.make(5, (0 until pads).toList(), bpm) ?: continue
            val good = played(c)
            // The roll begins where the written gap first falls to a quarter of a beat.
            val from = (1 until c.hits.size).first { c.hits[it].beat - c.hits[it - 1].beat < 0.3 } - 1
            val taps = good.mapIndexed { i, t -> if (i <= from) t else t.copy(ms = good[from].ms + (i - from) * gap) }
            assertEquals("$pads pads, $bpm BPM, $gap ms", -1, tried(c, taps))
        }
    }

    private fun rolled(bpm: Double, vararg ms: Long): Int {
        val c = PadChallenge.make(5, listOf(0, 1, 2), bpm)!!
        return tendency(c, ms.mapIndexed { i, t -> PadChallenge.Tap(c.hits[i].pad, t) })
    }

    /** A bounce that lands where a hit was awaited: seven out of seven, and still not « trop vite ». */
    @Test
    fun aBounceTakenForAHitIsNotSaidTooFast() {
        assertEquals("80 BPM", 0, rolled(80.0, 0, 750, 1500, 2250, 2345, 2442, 2628))
        assertEquals("100 BPM", 0, rolled(100.0, 0, 600, 1200, 1800, 1877, 1955, 2103))
        assertEquals("120 BPM", 0, rolled(120.0, 0, 500, 1000, 1500, 1565, 1630, 1752))
    }

    /** A hand squeezes its roll unevenly: every gap of it is short, none is a bounce. */
    @Test
    fun anUnevenlySqueezedRollIsStillSaidTooFast() {
        assertEquals("80, 80, 89 ms", -1, rolled(120.0, 0, 500, 1000, 1500, 1580, 1660, 1749))
        assertEquals("96, 96, 107 ms", -1, rolled(100.0, 0, 600, 1200, 1800, 1896, 1992, 2099))
        assertEquals("90, 90, 69 ms", -1, rolled(120.0, 0, 500, 1000, 1500, 1590, 1680, 1749))
        assertEquals("135, 135, 100 ms", -1, rolled(80.0, 0, 750, 1500, 2250, 2385, 2520, 2620))
    }

    /** At 120 BPM a written sixteenth lasts 125 ms, hardly more than a bounce: a whole try a little fast has none in it. */
    @Test
    fun aWholeTryALittleFastIsStillSaidTooFast() {
        assertEquals("level 5", -1, rolled(120.0, 0, 475, 950, 1425, 1544, 1662, 1781))
        val c = PadChallenge.make(6, listOf(0, 1, 2), 120.0)!!
        val ms = listOf(0L, 356, 475, 712, 1069, 1425, 1662, 1781)
        assertEquals("level 6", -1, tendency(c, ms.mapIndexed { i, t -> PadChallenge.Tap(c.hits[i].pad, t) }))
    }

    /** A whole roll a quarter too short: its last hit is no bounce. */
    @Test
    fun aRollAQuarterTooShortIsStillSaidTooFast() {
        assertEquals("114, 114, 112 ms", -1, rolled(100.0, 0, 600, 1200, 1800, 1914, 2028, 2140))
        assertEquals("95, 95, 87 ms", -1, rolled(120.0, 0, 500, 1000, 1500, 1595, 1690, 1777))
    }
}
