package com.pocketstudio.model.tuto

import com.pocketstudio.model.allScenes
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L01, TUTOA-09 (disco, Facile, « touche les 4 cases du dernier temps » while Zeig's mir laid a « Roulement » ×4
 * on one cell, and the 4 cells touched ticked nothing). Acceptance: quand l'étape demande 4 cases sur le dernier temps,
 * la démo montre ce geste-là (pas un roulement) et toucher ces 4 cases valide l'étape. The fill check (TutoKind, out of
 * the lot) waits for a roll when the part builds up: so every fill step whose demo lays a roll asks a « Roulement »,
 * and a step that asks cells gets cells from its demo, at every level; the demo ticks the step.
 */
class L01FillSaysTheDemoGestureTest {
    @Test
    fun theFillTextAsksWhatTheDemoDoes() {
        val bad = mutableListOf<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.check == "fill") {
                    val shown = TutoChecks.show(s, p, target, level)
                    val text = s.textFor(level)
                    val rolled = shown != null && shown.allScenes.any { sc -> sc.drums.lanes.any { l -> l.hits.values.any { it.repeats >= 3 } } } &&
                        !p.allScenes.any { sc -> sc.drums.lanes.any { l -> l.hits.values.any { it.repeats >= 3 } } }
                    if (rolled && "« Roulement »" !in text) bad += "$style/${level.code}/${s.id}: the demo rolls, the text asks: $text"
                    if (shown == null || !TutoChecks.done(s, shown, target)) bad += "$style/${level.code}/${s.id}: the demo does not tick the step"
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
            }
        }
        assertTrue("${bad.size} fill steps:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
