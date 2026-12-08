package com.pocketstudio.model.tuto

import com.pocketstudio.model.allScenes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F23, DIALOG-58 (drill, Pro, step « fill »: « appui long sur le dernier coup, puis « Roulement » ×4 »; rolling
 * the Pré-refrain's last hat hit was refused, the check only looked at the beat before the end). Acceptance: dans le
 * tuto Drill, à l'étape « fill », poser un roulement ×4 sur un coup de charley existant est accepté (the last one of
 * the bar, as the words say; an earlier one is not the gesture asked), and the demo rolls that hit.
 */
class F23DrillFillLastHitTest {
    private val target = TutoTarget.of("drill")!!

    private fun reachFill(): Pair<TutoStep, com.pocketstudio.model.Project> {
        var p = target.blank()
        for (s in TutoCourse.of("drill")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.check == "fill") return s to p
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, TutoLevel.Pro) ?: p
        }
        error("no fill step in drill Pro")
    }

    private fun rolled(p: com.pocketstudio.model.Project, step: TutoStep, pick: (List<Int>) -> Int): com.pocketstudio.model.Project {
        val lane = TutoChecks.laneOf(TutoChecks.fillRole(step))
        val label = step.part.split(',').first().trim()
        return p.copy(scenes = p.scenes.map { sc ->
            if (sc.label != label) sc else {
                val l = sc.drums.lanes[lane]
                val bar = p.stepsPerBar
                val at = pick(l.hits.keys.filter { it >= sc.drums.steps - bar }.sorted())
                sc.copy(drums = sc.drums.copy(lanes = sc.drums.lanes.toMutableList().also {
                    it[lane] = l.copy(hits = l.hits + (at to l.hits.getValue(at).copy(repeats = 4)))
                }))
            }
        })
    }

    @Test
    fun rollingTheLastHatHitOfTheBarTicksTheStep() {
        val (step, p) = reachFill()
        assertTrue("the step's words ask the last hit", "dernier coup" in step.textFor(TutoLevel.Pro))
        assertTrue("rolling the last hat hit ×4 must tick « fill »", TutoChecks.done(step, rolled(p, step) { it.last() }, target))
    }

    @Test
    fun rollingAnEarlierHitDoesNot() {
        val (step, p) = reachFill()
        assertFalse("the first hit of the bar is not the last one", TutoChecks.done(step, rolled(p, step) { it.first() }, target))
    }

    @Test
    fun theDemoRollsAnExistingHit() {
        val (step, p) = reachFill()
        val shown = TutoChecks.show(step, p, target, TutoLevel.Pro)!!
        val lane = TutoChecks.laneOf(TutoChecks.fillRole(step))
        val label = step.part.split(',').first().trim()
        val before = p.allScenes.first { it.label == label }.drums.lanes[lane].hits.keys
        val after = shown.allScenes.first { it.label == label }.drums.lanes[lane].hits
        val roll = after.filterValues { it.repeats >= 3 }.keys
        assertTrue("the demo rolls a hit the bar already had: $roll vs $before", roll.isNotEmpty() && roll.all { it in before })
        assertTrue(TutoChecks.done(step, shown, target))
    }
}
