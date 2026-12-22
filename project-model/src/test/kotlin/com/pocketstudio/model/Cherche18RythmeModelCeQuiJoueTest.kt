package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** CHERCHE-18: « Ce qui joue » tells a curve by what is played of it, not by the points past the loop's end. */
class Cherche18RythmeModelCeQuiJoueTest {
    private val line = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)).withStepLine(0, 0f, 31, 1f)

    private fun project(steps: Int, lane: AutomationLane) = Project(drums = DrumPattern(steps = steps).toggle(0, 0), automation = listOf(lane))

    private fun last(p: Project) = p.whatActs(0).filterIsInstance<Acting.Moves>().single().shape.last

    @Test
    fun aRiseCutByAShorterLoopEndsWhereItIsHeard() = assertEquals(0.48f, last(project(16, line)), 0.03f)

    @Test
    fun control_theWholeRiseIsHeardOverTwoBars() = assertEquals(1f, last(project(32, line)), 0.03f)

    @Test
    fun aPartWhosePointsAreAllPastTheLoopIsNotMoving() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE,
            sceneValues = mapOf(0 to List(128) { if (it in 16..31) (it - 16) / 15f else null }))
        assertNull(lane.shapeIn(project(16, lane), 0))
    }
}
