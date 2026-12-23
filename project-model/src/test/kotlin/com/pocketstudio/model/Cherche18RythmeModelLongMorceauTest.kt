package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a fade in a song of more than 256 bars, and a version taken back with the 16 curves taken. */
class Cherche18RythmeModelLongMorceauTest {
    private val master = AutoTarget.masterVolume()

    private fun song(parts: Int): Project {
        val p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized()
        return p.copy(song = List(parts) { SongPart(0, bars = 100) }).sanitized()
    }

    private fun Project.level(bar: Int): Float? {
        val l = automation.firstOrNull { it.target == master } ?: return null
        return l.songValueAtStep(bar * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)
    }

    @Test
    fun control_theLastPartOfATwoHundredBarSongFades() {
        val p = song(2).fadeOut(1)
        assertEquals(200, p.songBars)
        assertEquals(PartIntents.FADE_FLOOR, p.level(199)!!, 0.01f)
    }

    @Test
    fun aPartStartingPastBar256Fades() {
        val p = song(4)
        assertEquals("no curve yet", 0, p.automation.size)
        assertNotNull("« Fondu de sortie » made a curve", p.fadeOut(3).level(399))
    }

    @Test
    fun aFadeAcrossBar256GoesToTheEndOfItsPart() {
        val p = song(3).fadeOut(2)
        assertEquals(300, p.songBars)
        assertEquals("the last bar is faded, not back at full level", PartIntents.FADE_FLOOR, p.level(299)!!, 0.01f)
    }

    @Test
    fun theEndingOfALongSongFades() {
        val p = song(4).withEnding()
        assertEquals("the ending is there", 5, p.song.size)
        assertNotNull("« Fin » made its fade", p.level(p.songBars - 1))
    }

    private fun back(curvesSince: Int): Project {
        val p = song(1).fadeOut(0).withVersionKept(SongVersion.RESTORE, 1L)
        assertTrue(p.songVersions.single().automation.any { it.target == master })
        val since = (0 until curvesSince).map { AutomationLane(AutoTarget(AutoTarget.SEND, it % 8, it / 8)).withPoint(0, 0.5f) }
        val q = p.copy(automation = since).sanitized()
        assertEquals("the curves drawn since", curvesSince, q.automation.size)
        return q.restoreVersion(0, 2L)
    }

    @Test
    fun control_aVersionTakenBackHasItsFade() = assertNotNull(back(15).level(99))

    @Test
    fun aVersionTakenBackHasItsFadeWithTheSixteenCurvesTaken() = assertNotNull(back(16).level(99))
}
