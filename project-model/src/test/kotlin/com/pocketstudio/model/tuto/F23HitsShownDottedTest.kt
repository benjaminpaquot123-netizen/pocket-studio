package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F23, TUTOB-66 (« touche 4 cases » on a variation's pad: no cell in dotted lines, the step said how many but not
 * where). Acceptance: quand l'étape me demande des coups, je vois combien et où, et elle ne se valide pas dès le
 * premier. Every « changed:drums » step that counts cells dots exactly the cells its demo lays, on its pad, and one
 * of them touched does not tick it.
 */
class F23HitsShownDottedTest {
    @Test
    fun aStepThatCountsHitsDotsThemAndWaitsForAll() {
        val bad = mutableListOf<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.check.startsWith("changed:drums:")) check(style, level, s, p, target, bad)?.let { seen++ }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
            }
        }
        assertTrue("no step counting hits was found", seen > 0)
        assertTrue("${bad.size} steps:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    private fun check(style: String, level: TutoLevel, s: TutoStep, p: Project, target: TutoTarget, bad: MutableList<String>): Unit? {
        val label = s.check.removePrefix("changed:drums:")
        val lane = TutoChecks.laneOf(s.target)
        val i = TutoChecks.sceneLabelled(p, label).takeIf { it >= 0 } ?: return null
        val before = TutoChecks.sceneAt(p, i)
        val shown = TutoChecks.show(s, p, target, level) ?: return null
        val after = TutoChecks.sceneAt(shown, i)
        val laid = after.drums.lanes[lane].hits.keys - before.drums.lanes[lane].hits.keys
        if (s.target.isBlank() || laid.size < 2) return null
        val at = "$style/${level.code}/${s.id}"
        val hint = TutoChecks.hint(s, target, before.drums.steps)
        if (hint == null) bad += "$at: ${laid.size} cells asked, none dotted"
        else if (hint.first != lane || hint.second != laid) bad += "$at: dotted ${hint.first}:${hint.second.sorted()}, the demo lays $lane:${laid.sorted()}"
        // One of them touched: not yet.
        val armed = TutoKind.of(s.check).arm(p)
        val one = TutoChecks.inScene(p, label) { q ->
            q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { j, l ->
                if (j == lane) l.copy(hits = l.hits + (laid.first() to after.drums.lanes[lane].hits.getValue(laid.first()))) else l
            }))
        }!!
        if (TutoKind.of(s.check).done(s, one, target, armed)) bad += "$at: ticked at the first of ${laid.size} cells"
        return Unit
    }
}
