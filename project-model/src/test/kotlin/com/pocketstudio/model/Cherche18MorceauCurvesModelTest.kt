package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « morceau »: red tests of the curves' own rules (one per defect of the report). */
class Cherche18MorceauCurvesModelTest {
    private val volume = AutoTarget(AutoTarget.VOLUME, 5)

    private fun song(lane: AutomationLane): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        return Project(
            drums = drums, scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Refrain")),
            song = listOf(SongPart(0, 2), SongPart(1, 2)), automation = listOf(lane),
        ).sanitized()
    }

    /** Control: a curve on the drums' loop is left at its last point. */
    @Test
    fun aLoopCurveIsLeftAtItsLastPoint() {
        val p = song(AutomationLane(volume).withPoint(0, 0.2f).withPoint(12, 0.9f))
        assertEquals(0.9f, p.automationBefore(1)[0]!!, 0.001f)
    }

    /**
     * « Sur toute la partie », no point on the first step: the second part starts where the first
     * part's last bar left the setting (0.9), until its own first point on step 4.
     */
    @Test
    fun aCurveOverTheWholePartIsLeftAtItsLastPoint() {
        val p = song(AutomationLane(volume, loopSteps = 32).withPoint(4, 0.2f).withPoint(20, 0.9f))
        assertEquals("the part's last point is on its bar 2", 0.9f, p.automationBefore(1)[0]!!, 0.001f)
    }
}
