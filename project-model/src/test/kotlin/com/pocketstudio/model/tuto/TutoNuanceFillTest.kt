package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Balayage P7, BAL7-05 (deep_house ch.10 toms: « touche les 2 cases encore vides de l'avant-dernier temps ») and BAL7-06
 * (reggaeton ch.12 fill, Pro: « touche 2 cases à la suite »). Acceptance: « l'étape ne se coche qu'avec les coups
 * demandés ». Every fill step of every course: when « Montre-moi » lays two hits or more, the user who lays only one of
 * them (each in turn) does not see the step ticked.
 */
class TutoNuanceFillTest {
    private fun onlyOne(p: Project, before: Project, keep: Triple<Int, Int, Int>): Project {
        var q = p
        for (i in p.allScenes.indices) {
            val was = before.allScenes.getOrNull(i) ?: continue
            val s = p.allScenes[i]
            val lanes = s.drums.lanes.mapIndexed { l, lane ->
                val old = was.drums.lanes.getOrNull(l)?.hits.orEmpty()
                lane.copy(hits = lane.hits.filter { (st, _) -> st in old || Triple(i, l, st) == keep })
            }
            q = if (q.scenes.isEmpty()) q.copy(drums = s.drums.copy(lanes = lanes))
            else q.switchScene(i).let { it.copy(drums = it.drums.copy(lanes = lanes)) }.switchScene(p.scene)
        }
        return q
    }

    @Test
    fun aFillTicksOnlyWithEveryHitAsked() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filterNot { it.manual || it.listening || it.check == "shared" }) {
                val o = TutoPlay.play(s, p, target, level)
                p = o.project
                val before = o.before
                if (s.check != "fill") continue
                // The stricter count must never refuse the demo's own gesture (fresh review): every fill still ticks.
                if (o.end != End.Done) { bad += "$style $level ${s.id}: « Montre-moi » ne la coche plus (${o.end})"; continue }
                if (before == null) continue
                val added = o.project.allScenes.flatMapIndexed { i, sc ->
                    sc.drums.lanes.flatMapIndexed { l, lane ->
                        val old = before.allScenes.getOrNull(i)?.drums?.lanes?.getOrNull(l)?.hits.orEmpty()
                        lane.hits.keys.filter { it !in old }.map { Triple(i, l, it) }
                    }
                }
                if (added.size < 2) continue
                seen++
                for (one in added) {
                    if (TutoPlay.done(s, onlyOne(o.project, before, one), target, TutoPlay.base(s, o.base, before))) {
                        bad += "$style $level ${s.id}: cochée avec 1 des ${added.size} coups (${one.third})"
                    }
                }
            }
        }
        assertTrue("only $seen", seen >= 2)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
