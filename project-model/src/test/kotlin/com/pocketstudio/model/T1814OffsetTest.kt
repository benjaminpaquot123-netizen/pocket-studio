package com.pocketstudio.model

import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T18-14, V2-103 « Je lis « Réussi » seulement quand chaque coup demandé est décalé » (half of them was enough). */
class T1814OffsetTest {
    private class Case(val style: String, val step: TutoStep, val target: TutoTarget, val before: Project)

    /** Every « offset: » step of the courses, on the song as it is when the step begins. */
    private fun cases(): List<Case> = TutoCourse.STYLES.flatMap { style ->
        val target = TutoTarget.of(style)!!
        TutoLevel.entries.flatMap { level ->
            val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
            steps.withIndex().filter { it.value.check.startsWith("offset:") }.map { (at, s) ->
                var p = target.blank()
                for (b in steps.take(at)) if (!TutoChecks.done(b, p, target)) p = TutoChecks.show(b, p, target) ?: p
                Case(style, s, target, p)
            }
        }
    }

    /** The hits « Montre-moi » moves, as (scene, pad, cell), and [before] with only [chosen] of them moved by 15 ms. */
    private fun moved(k: Case): List<Pair<Int, Int>> {
        val shown = TutoChecks.show(k.step, k.before, k.target)!!
        return shown.drums.lanes.flatMapIndexed { l, lane -> lane.hits.filter { (s, h) -> h.offset != (k.before.drums.lanes[l].hits[s]?.offset ?: 0f) }.keys.map { l to it } }
    }

    private fun with(k: Case, chosen: Collection<Pair<Int, Int>>): Project {
        val ms = if (k.step.check.endsWith(":early")) -15f else 15f
        return k.before.copy(drums = k.before.drums.copy(lanes = k.before.drums.lanes.mapIndexed { l, lane ->
            lane.copy(hits = lane.hits.mapValues { (s, h) -> if ((l to s) in chosen) h.copy(offset = ms) else h })
        }))
    }

    @Test fun everyHitAskedForIsMovedBeforeItIsDone() {
        val all = cases()
        assertTrue("witness: offset steps: ${all.map { it.style }}", all.size >= 3)
        for (k in all) {
            val name = "${k.style}/${k.step.id}"
            val words = k.step.textFor(k.step.shownAt ?: TutoLevel.Pro)
            val hits = moved(k)
            assertTrue("$name: hits to move", hits.size >= 2)
            assertFalse("$name: nothing moved", TutoChecks.done(k.step, k.before, k.target))
            assertTrue("$name: all moved", TutoChecks.done(k.step, with(k, hits), k.target))
            assertTrue("$name: « Montre-moi »", TutoChecks.done(k.step, TutoChecks.show(k.step, k.before, k.target)!!, k.target))
            val half = with(k, hits.take((hits.size + 1) / 2))
            if ("moitié" in words) { assertTrue("$name asks for half: « $words »", TutoChecks.done(k.step, half, k.target)); continue }
            val asked = if ("coup fort" in words) hits.filter { (l, s) -> k.before.drums.lanes[l].hits.getValue(s).velocity > 0.7f } else hits
            for (left in asked) assertFalse("$name: $left left in place", TutoChecks.done(k.step, with(k, asked - left), k.target))
            assertTrue("$name: the hits asked for, no other", TutoChecks.done(k.step, with(k, asked), k.target))
        }
    }
}
