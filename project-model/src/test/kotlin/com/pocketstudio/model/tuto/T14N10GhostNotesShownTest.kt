package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 14, N10 (deep_house Pro, ch. 2 « hat_do », seat lotA/d #34-#36): the card says « le contretemps fort et les
 * fantômes doux autour », and « Muéstramelo » laid every hat at 100 %, because a later Pro step (« hat_vel ») teaches
 * the strength. Acceptance: « Montre-moi montre les notes fantômes demandées. »
 */
class T14N10GhostNotesShownTest {
    private fun upTo(style: String, level: TutoLevel, id: String): Pair<TutoStep, Project> {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
            if (s.id == id) return s to p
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

    @Test
    fun showMeLaysTheGhostNotesTheProCardAsks() {
        val target = TutoTarget.of("deep_house")!!
        for (level in listOf(TutoLevel.Pro, TutoLevel.Facile)) {
            val (s, p) = upTo("deep_house", level, "hat_do")
            val shown = TutoChecks.demo(s, p, target, level)!!.let { d -> d.frames.last() }
            val hits = shown.drums.lanes[TutoChecks.laneOf("hat")].hits.values
            assertTrue("$level: some hat hits are soft (ghosts): ${hits.map { it.velocity }}", hits.any { it.velocity < 0.9f })
            assertTrue("$level: some hat hits are loud: ${hits.map { it.velocity }}", hits.any { it.velocity >= 0.9f })
            assertTrue("$level: the demonstration ticks the step", TutoChecks.done(s, shown, target, null))
        }
    }
}
