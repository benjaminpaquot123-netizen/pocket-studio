package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L33, REV-262: « Je le fais » on a loop curve step turned the user's song curve on that knob into the step's
 * « Par partie » lane (the song curve lost), and with every curve lane drawn it did nothing: the step never ticked.
 * Acceptance: « Je le fais » ne retire pas une courbe de l'utilisateur et l'étape se coche quand tout est plein.
 */
class L33CurveKeepsMineTest {
    private class Case(val style: String, val step: TutoStep, val target: TutoTarget, val base: Project, val knob: AutoTarget)

    private fun cases(): List<Case> = TutoCourse.STYLES.flatMap { style ->
        val target = TutoTarget.of(style)!!
        val base = target.song.copy(automation = emptyList())
        TutoCourse.of(style)!!.chapters.flatMap { it.steps }.filter { it.check.startsWith("automation") }.mapNotNull { s ->
            val shown = TutoChecks.show(s, base, target) ?: return@mapNotNull null
            Case(style, s, target, shown.copy(automation = emptyList()), shown.automation.single().target)
        }
    }

    private fun drawnSend(n: Int) = AutomationLane(AutoTarget(AutoTarget.SEND, n, 0, 0), values = List(AutomationLane.STEPS) { if (it == 2) 0.3f + n / 100f else null })

    @Test
    fun mySongCurveOnTheLoopStepsKnobIsKept() {
        val loops = cases().filter { it.step.check == "automation:loop" && it.step.target != TutoTarget.ACID }
        assertTrue("loop steps: ${loops.size}", loops.isNotEmpty())
        for (c in loops) {
            val spans = TutoChecks.spansOf(c.base, TutoChecks.partsOf(c.step).first()).ifEmpty { listOf(0 to 8) }
            val far = spans.maxOf { (at, bars) -> at + bars } + 3
            val song = AutomationLane(c.knob, mode = AutomationLane.SONG).withSongPoint(far, 0.42f)
            val over = TutoChecks.show(c.step, c.base.copy(automation = listOf(song)), c.target)!!
            assertTrue("${c.style}/${c.step.id}: does not tick over my song curve", TutoChecks.done(c.step, over, c.target))
            val mine = over.automation.singleOrNull { it.target == c.knob }
            assertEquals("${c.style}/${c.step.id}: my song curve lost", 0.42f, mine?.takeIf { it.mode == AutomationLane.SONG }?.songValues?.getOrNull(far))
        }
    }

    @Test
    fun theStepTicksWithEveryLaneDrawn() {
        for (c in cases()) {
            val all = List(AutomationLane.MAX_LANES) { drawnSend(it) }
            val shown = TutoChecks.show(c.step, c.base.copy(automation = all), c.target)
            assertTrue("${c.style}/${c.step.id}: nothing done with every lane drawn", shown != null)
            assertTrue("${c.style}/${c.step.id}: does not tick with every lane drawn", TutoChecks.done(c.step, shown!!, c.target))
            assertTrue("${c.style}/${c.step.id}: more lanes than the engine holds", shown.automation.size <= AutomationLane.MAX_LANES)
            assertEquals("${c.style}/${c.step.id}: more than one of my curves gone", AutomationLane.MAX_LANES - 1, all.count { it in shown.automation })
        }
    }
}
