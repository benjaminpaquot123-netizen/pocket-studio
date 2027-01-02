package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme-429: a version taken back keeps its fade, with the sixteen curves taken too. */
class RepRestesFilVersionTest {
    private val master = AutoTarget.masterVolume()

    private fun Project.level(bar: Int): Float? {
        val l = automation.firstOrNull { it.target == master } ?: return null
        return l.songValueAtStep(bar * stepsPerBar, songBars * l.pointsPerBar(beatsPerBar), stepsPerBar)
    }

    private fun back(curvesSince: Int): Project {
        val drawn = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized()
        val p = drawn.copy(song = listOf(SongPart(0, bars = 100))).sanitized().fadeOut(0).withVersionKept(SongVersion.RESTORE, 1L)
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

    /** The room is made by one curve only: the fifteen others stay. */
    @Test
    fun theFadeTakesTheRoomOfOneCurveOnly() {
        val back = back(16)
        assertEquals(AutomationLane.MAX_LANES, back.automation.size)
        assertEquals(15, back.automation.count { it.target.kind == AutoTarget.SEND })
    }
}
