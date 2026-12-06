package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, series 3, N1 (ch. 13, « automatise la Coupure sur le Drop », seats d and e): « Montre-moi » played and no curve
 * was drawn on the screen. The loop curve went on the Drop's own loop while the screen showed another part, whose curve
 * stayed flat. Acceptance: « Montre-moi me dessine la courbe là où je la vois. » Every Pro loop-curve step of every
 * style, from each part: the demonstration's frames show the step's part, with its curve drawn there.
 */
class T9S3DemoDrawsTheCurveTest {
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

    @Test
    fun theDemonstrationDrawsTheLoopCurveInThePartShown() {
        val steps = TutoCourse.STYLES.flatMap { style ->
            TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.filter { it.check == "automation:" + TutoChecks.LOOP_SHAPE }.map { style to it }
        }
        assertTrue("techno's filter among them: $steps", steps.any { it.first == "techno" && it.second.id == "filter" })
        val flat = ArrayList<String>()
        for ((style, s) in steps) {
            val target = TutoTarget.of(style)!!
            val start = upTo(style, s.id)
            for (from in start.allScenes.indices.filter { !start.allScenes[it].isEmpty }) {
                val p = start.switchScene(from)
                val demo = TutoPlay.showMe(s, p, target, TutoLevel.Pro) ?: run { flat += "$style/${s.id} from part $from: no demonstration"; null } ?: continue
                val last = demo.frames.last()
                val part = TutoChecks.namedScene(p, TutoChecks.partsOf(s).first())
                if (last.scene != part) flat += "$style/${s.id} from part $from: shows part ${last.scene}, the curve is on part $part"
                val drawn = last.automation.any { l -> l.valuesFor(last.scene).filterNotNull().distinct().size > 1 }
                if (!drawn) flat += "$style/${s.id} from part $from: no curve drawn in the part shown"
            }
        }
        assertEquals("${flat.size} demonstrations without their curve:\n" + flat.take(30).joinToString("\n"), 0, flat.size)
    }
}
