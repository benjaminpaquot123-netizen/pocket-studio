package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** P-47, S-05-1: a take of a whole number of bars turns on its own length, never on the nearest power of two. */
class P47LoopBarsTest {
    /** 120 BPM in four: a bar lasts 2 s. */
    @Test
    fun aTakeOfWholeBarsKeepsItsLength() =
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 12), listOf(1, 2, 3, 4, 5, 6, 7, 12).map { LiveCells.loopBars(it * 2.0, 120.0, 4) })

    @Test
    fun aTakeAHairOffKeepsItsBarsToo() = assertEquals(listOf(3, 5), listOf(6.04, 9.97).map { LiveCells.loopBars(it, 120.0, 4) })

    /** Control: a sound that is no whole number of bars still goes to the nearest power of two. */
    @Test
    fun control_aSoundBetweenTwoBarsIsFitted() = assertEquals(listOf(4, 4), listOf(7.0, 9.0).map { LiveCells.loopBars(it, 120.0, 4) })
}
