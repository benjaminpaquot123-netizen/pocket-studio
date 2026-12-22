package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: what a challenge says of the player's pace. */
class Cherche18LiveDefiModelTest {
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
}
