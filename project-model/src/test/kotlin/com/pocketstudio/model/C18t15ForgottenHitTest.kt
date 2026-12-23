package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-live-68: one hit forgotten in a challenge, all the others exactly on their place. */
class C18t15ForgottenHitTest {
    private fun without(level: Int, skipped: Int): PadChallenge.Result {
        val c = PadChallenge.make(level, listOf(8, 9, 10), 120.0)!!
        val taps = c.hits.withIndex().filter { it.index != skipped }.map { (_, h) -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs)) }
        return PadChallenge.score(c, taps)
    }

    private fun missed(r: PadChallenge.Result) = r.matched.indices.filter { !r.matched[it] }

    /** Witness: away from the rolls, the hit forgotten is the one shown, and the pace is not blamed. */
    @Test
    fun aHitForgottenInASlowRhythmIsTheOneShown() {
        val r = without(2, 2)
        assertEquals(listOf(2), missed(r))
        assertEquals(0, r.tendency)
    }

    @Test
    fun aHitForgottenInTheRollIsTheOneShown() = assertEquals(listOf(4), missed(without(5, 4)))

    /** Every touch is on its beat: no « Un peu trop lent. » */
    @Test
    fun aRollPlayedOnTimeIsNotSaidTooSlow() = assertEquals(0, without(5, 4).tendency)

    @Test
    fun aHitForgottenInTheBossIsTheOneShown() = assertEquals(listOf(6), missed(without(6, 6)))

    /** Any hit but the first (the places are counted from it), of any level, played on time or a little unsteady. */
    @Test
    fun anyHitForgottenIsTheOneShown() {
        for (level in 1..PadChallenge.LEVELS.size) for (skipped in 1 until PadChallenge.LEVELS[level - 1].notes.size) for (late in listOf(0L, 20L, -20L)) {
            val c = PadChallenge.make(level, listOf(8, 9, 10), 120.0)!!
            val taps = c.hits.withIndex().filter { it.index != skipped }.mapIndexed { n, (_, h) ->
                PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs) + if (n % 2 == 1) late else 0L)
            }
            val r = PadChallenge.score(c, taps)
            assertEquals("level $level, hit $skipped, $late ms", listOf(skipped), missed(r))
            assertEquals("level $level, hit $skipped, $late ms", 0, r.tendency)
        }
    }

    /** Nothing forgotten: every hit is found, none extra. */
    @Test
    fun theWholeRhythmIsStillWhole() {
        for (level in 1..PadChallenge.LEVELS.size) {
            val r = without(level, -1)
            assertEquals("level $level", listOf(r.total, 0, 3, 0), listOf(r.right, r.extra, r.stars, r.tendency))
        }
    }

    /** The first hit too, wherever the pads tell it (« Boum boum » is four times the same hit: the last is shown). */
    @Test
    fun theFirstHitForgottenIsTheOneShown() {
        for (level in 2..PadChallenge.LEVELS.size) {
            val r = without(level, 0)
            assertEquals("level $level", listOf(0), missed(r))
            assertEquals("level $level", listOf(r.total - 1, 0, 0), listOf(r.right, r.extra, r.tendency))
        }
    }

    /** A first touch a little early moves every place: the hit forgotten is still the one shown. */
    @Test
    fun anEarlyFirstTouchDoesNotMoveTheForgottenHit() {
        val c = PadChallenge.make(5, listOf(8, 9, 10), 120.0)!!
        val taps = c.hits.dropLast(1).mapIndexed { i, h -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs) + if (i == 0) 0L else 70L) }
        assertEquals(listOf(6), missed(PadChallenge.score(c, taps)))
    }
}
