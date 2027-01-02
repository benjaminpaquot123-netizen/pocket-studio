package com.pocketstudio.app.remix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-28B, C18-remix-125: the line under the song does not say it is fitted when its tempo is out of reach. */
class C18t28bTempoLineTest {
    /** Song at 85, project at 174: nothing is fitted. */
    @Test
    fun aSongTooFarFromTheTempoIsNotSaidToFollowIt() {
        val line = tempoLine(true, 85.0, 174.0)
        assertFalse(line, line.contains("se cale sur le tempo"))
        assertEquals("said as a song that keeps its speed", tempoLine(false, 85.0, 174.0), line)
    }

    @Test
    fun control_aSongWithinReachIsSaidToFollow() = assertTrue(tempoLine(true, 120.0, 174.0).contains("se cale sur le tempo"))

    /** Exactly twice and exactly half are still fitted. */
    @Test
    fun control_twiceAndHalfAreSaidToFollow() {
        assertTrue(tempoLine(true, 174.0, 87.0).contains("se cale sur le tempo"))
        assertTrue(tempoLine(true, 87.0, 174.0).contains("se cale sur le tempo"))
    }
}
