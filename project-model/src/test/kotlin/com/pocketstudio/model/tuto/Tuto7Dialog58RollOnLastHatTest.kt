package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot TUTO-7, DIALOG-58 (grave). Acceptance: quand je pose un Roll ×4 sur un coup de charley existant (le dernier coup
 * de la dernière mesure du Pré-refrain, comme le dit l'étape), l'étape du tuto l'accepte. Drill's Pré-refrain hats stop
 * on case 12 of bar 2 (cell 27 of 32); the check only looked at the last beat (cells 28..31), so the roll the words ask
 * for ticked nothing, and the demo laid a new hit on cell 31 instead of rolling « le dernier coup ».
 */
class Tuto7Dialog58RollOnLastHatTest {
    private val target = TutoTarget.of("drill")!!

    private fun atFill(level: TutoLevel): Pair<TutoStep, Project> {
        var p = target.blank()
        for (s in TutoCourse.of("drill")!!.chaptersFor(level).flatMap { it.steps }) {
            if (s.check == "fill") return s to p
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
        }
        error("no fill step in drill ${level.code}")
    }

    private fun lastHat(p: Project, step: TutoStep): Int {
        val sc = p.allScenes[TutoChecks.sceneLabelled(p, TutoChecks.partsOf(step).first())]
        val lanes = TutoChecks.lanesOf(TutoChecks.fillRole(step), target)
        val end = sc.drums.steps - TutoChecks.fillEnd(step, target)
        return lanes.flatMap { l -> sc.drums.lanes[l].hits.keys }.filter { it < end }.max()
    }

    @Test
    fun aRollOnTheLastHatHitTicksTheStep() {
        val (step, p) = atFill(TutoLevel.Pro)
        val at = lastHat(p, step)
        val lane = TutoChecks.lanesOf(TutoChecks.fillRole(step), target).first { l ->
            p.allScenes[TutoChecks.sceneLabelled(p, "Pré-refrain")].drums.lanes[l].hits.containsKey(at)
        }
        val rolled = TutoChecks.inScene(p, TutoChecks.partsOf(step).first()) { q ->
            q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { i, l ->
                if (i != lane) l else l.copy(hits = l.hits + (at to l.hits.getValue(at).copy(repeats = 4)))
            }))
        }
        assertNotNull(rolled)
        assertTrue("Roll ×4 on the last hat hit (cell $at) must tick the fill step", TutoChecks.done(step, rolled!!, target))
    }

    @Test
    fun theDemoRollsTheLastHitTheWordsName() {
        val (step, p) = atFill(TutoLevel.Pro)
        val at = lastHat(p, step)
        val shown = TutoChecks.show(step, p, target, TutoLevel.Pro)!!
        val sc = shown.allScenes[TutoChecks.sceneLabelled(shown, TutoChecks.partsOf(step).first())]
        val rolledAt = TutoChecks.lanesOf(TutoChecks.fillRole(step), target).flatMap { l -> sc.drums.lanes[l].hits.filterValues { it.repeats >= 4 }.keys }
        assertTrue("the demo rolls « le dernier coup » (cell $at), it rolled $rolledAt", rolledAt == listOf(at))
        assertTrue(TutoChecks.done(step, shown, target))
    }

    @Test
    fun theLineItsOwnTripletRollDoesNotTickTheStep() {
        val (step, p) = atFill(TutoLevel.Pro)
        val at = lastHat(p, step)
        val tripled = TutoChecks.inScene(p, TutoChecks.partsOf(step).first()) { q ->
            q.copy(drums = q.drums.copy(lanes = q.drums.lanes.map { l ->
                if (!l.hits.containsKey(at)) l else l.copy(hits = l.hits + (at to l.hits.getValue(at).copy(repeats = 3)))
            }))
        }!!
        assertTrue("drill's own ×3 on the last hat (cell $at) is not the ×4 asked", !TutoChecks.done(step, tripled, target))
    }
}
