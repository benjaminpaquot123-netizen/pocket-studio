package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T17-02: what was just played is still there once the clock has changed (play, stop). */
class RepT17PrisesModelTest {
    @Test
    fun theLastClockPlayedOnIsStillCapturedAfterItChanged() {
        val m = PlayedMemory()
        m.newEpoch(playing = true)
        m.noteOn(0, 60, 0.8f, 64.0)
        m.noteOff(0, 60, 66.0)
        m.noteOn(0, 62, 0.8f, 72.0)
        m.noteOff(0, 62, 74.0)
        m.newEpoch(playing = false)
        // The wall's clock has nothing to do with the music's.
        for (now in listOf(3.0, 90_000.0)) {
            val c = m.capture(now, 8, 16)
            assertEquals(listOf(60, 62), c.notes.map { it.pitch })
            assertEquals(listOf(0.0, 8.0), c.notes.map { it.start })
            assertTrue("its bars are the music's", c.playing)
            assertEquals(4, c.firstBar)
        }
    }

    @Test
    fun aNotePlayedOnTheNewClockStartsAfresh() {
        val m = PlayedMemory()
        m.newEpoch(playing = true)
        m.noteOn(0, 60, 0.8f, 64.0)
        m.noteOff(0, 60, 66.0)
        m.newEpoch(playing = false)
        m.noteOn(0, 62, 0.8f, 5.0)
        m.noteOff(0, 62, 6.0)
        assertEquals("two clocks do not line up: the last one played on", listOf(62), m.capture(10.0, 8, 16).notes.map { it.pitch })
    }

    @Test
    fun aPauseBeforeKeepingForgetsNothing() {
        val m = PlayedMemory()
        m.newEpoch(playing = false)
        m.noteOn(0, 60, 0.8f, 10.0)
        m.noteOff(0, 60, 12.0)
        // Twenty bars later: the last bars played are counted from the last note, not from the tap.
        assertEquals(listOf(60), m.capture(10.0 + 20 * 16, 8, 16).notes.map { it.pitch })
    }
}
