package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: one hit forgotten in a challenge, all the others exactly on their place. */
class Cherche18LiveRoulementModelTest {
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
}
