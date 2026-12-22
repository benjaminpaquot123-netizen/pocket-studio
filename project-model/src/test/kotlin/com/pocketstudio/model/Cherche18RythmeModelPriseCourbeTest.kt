package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-rythme-320: a Live take that touches a setting writes down the curve as it was heard before the touch. */
class Cherche18RythmeModelPriseCourbeTest {
    private val cutoff = AutoTarget.acid(0)

    /** One part, drums of one bar. */
    private fun project(lane: AutomationLane): Project = Project(
        scenes = listOf(Scene("A", drums = DrumPattern().toggle(0, 0))),
        scene = 0, drums = DrumPattern().toggle(0, 0), automation = listOf(lane),
    ).sanitized()

    /** What the song keeps of [lane], beat by beat, after a take of three bars touched at beat 9. */
    private fun written(lane: AutomationLane): List<Float?> {
        val take = PerformanceTake(0, LiveState.on(0, 0))
        take.gesture(cutoff, 0.5f, 36.0, 0.4f)
        return project(lane).writeTake(take, 48, append = false).project.automation.single().songCurve(12)
    }

    @Test
    fun aWholePartCurveIsKeptAsHeardUpToTheGesture() {
        val lane = AutomationLane(cutoff).withPoint(0, 0.2f).withPoint(16, 0.8f).copy(loopSteps = 32)
        assertEquals(
            "The two-bar curve before the gesture",
            List(4) { 0.2f } + List(4) { 0.8f } + 0.2f + List(3) { 0.5f }, written(lane),
        )
    }

    /** The grid runs since step 0; the take starts on bar 2, in the middle of the two-bar curve. */
    @Test
    fun aTakeStartedInTheMiddleOfTheLoopKeepsTheCurveAsHeard() {
        val lane = AutomationLane(cutoff).withPoint(0, 0.2f).withPoint(16, 0.8f).copy(loopSteps = 32)
        val take = PerformanceTake(16, LiveState.on(0, 0))
        take.gesture(cutoff, 0.5f, 16 + 36.0, 0.4f)
        val curve = project(lane).writeTake(take, 16 + 48, append = false).project.automation.single().songCurve(12)
        assertEquals("From the curve's second bar", List(4) { 0.8f } + List(4) { 0.2f } + 0.8f + List(3) { 0.5f }, curve)
    }

    @Test
    fun control_aOneBarCurveIsKeptAsHeardUpToTheGesture() {
        val lane = AutomationLane(cutoff).withPoint(0, 0.2f).withPoint(8, 0.8f)
        assertEquals(
            listOf(0.2f, 0.2f, 0.8f, 0.8f, 0.2f, 0.2f, 0.8f, 0.8f, 0.2f, 0.5f, 0.5f, 0.5f), written(lane),
        )
    }
}
