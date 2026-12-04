package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 14, G1 (deep_house Pro, ch. 11, step 2, seat lotA/d #215-#247): « automatise la Coupure du filtre des Accords dans
 * le Break ». The seat picked Accords, « Filtre (balayage) » and drew a rising curve: the app's new lane is a loop lane
 * (the default mode), and only « par partie » and song lanes counted, so the step never ticked and the final Bravo never
 * came. Acceptance: « J'automatise la coupure des Accords comme demandé, l'étape se valide et j'obtiens le Bravo. »
 */
class T14G1LoopCurveTest {
    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    private fun step(style: String, id: String) = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == id }

    /** What the app does: « Filtre (balayage) » puts a filter in the strip's first free slot and a loop lane on its cutoff. */
    private fun appFilterLane(p: Project, role: String, values: List<Float?>): Project {
        val ch = InstrumentTrack.mixerChannel(TutoChecks.trackFor(p, role)!!)
        val q = TutoChecks.withInsert(p, ch, com.pocketstudio.model.Insert(EffectType.FILTER.ordinal, listOf(1f, 0.25f, 0f, 1f)))!!
        val slot = q.mixer.channels[ch].inserts.indexOfFirst { it.effect == EffectType.FILTER }
        val lane = AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, 0))
        return q.copy(automation = q.automation + lane.copy(values = values + List(AutomationLane.STEPS - values.size) { null }))
    }

    @Test
    fun aRisingCurveDrawnOnTheNewFilterLaneTicksTheStep() {
        val target = TutoTarget.of("deep_house")!!
        val s = step("deep_house", "filter")
        val p = upTo("deep_house", "filter")
        assertFalse("not done before the curve", TutoChecks.done(s, p, target, null))
        val drawn = appFilterLane(p, "pad", List(16) { i -> 0.1f + 0.9f * i / 15f })
        assertTrue("a rising curve drawn on the Accords' filter ticks the step", TutoChecks.done(s, drawn, target, null))
        val flat = appFilterLane(p, "pad", List(16) { 0.5f })
        assertFalse("a flat curve does not", TutoChecks.done(s, flat, target, null))
        val falling = appFilterLane(p, "pad", List(16) { i -> 1f - 0.9f * i / 15f })
        assertFalse("a falling curve does not", TutoChecks.done(s, falling, target, null))
    }

    @Test
    fun theDemonstrationOverAnEmptyLaneOfMineDrawsTheCurve() {
        val target = TutoTarget.of("deep_house")!!
        val s = step("deep_house", "filter")
        val p = appFilterLane(upTo("deep_house", "filter"), "pad", emptyList())
        val shown = TutoChecks.show(s, p, target)
        assertNotNull("Montre-moi has something to show", shown)
        assertTrue("its end ticks the step", TutoChecks.done(s, shown!!, target, null))
    }
}
