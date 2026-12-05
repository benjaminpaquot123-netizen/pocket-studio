package com.pocketstudio.model.tuto

import com.pocketstudio.model.Hit
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, L6, D18: « En reggaeton, chapitre 12 : quand je touche 3 cases de timbales à la suite juste avant le
 * dernier temps, l'étape se coche, sans case « ×4 ». » Every "fill" step whose words ask 3 cells in a row (no
 * « Roulement »), at both levels, walked as the app plays them: the 3 cells laid on its pad, in its part, right
 * before where it ends, tick it.
 */
class Tour10L6FillTest {
    @Test
    fun threeCellsInARowTickAFillThatAsksNoRoll() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.manual || s.listening || s.check == "shared") continue
                val o = TutoPlay.play(s, p, target, level)
                val text = s.textFor(level)
                if (s.check == "fill" && Regex("""3 cases à la suite""").containsMatchIn(text) && "Roulement" !in text) {
                    seen++
                    val start = o.before
                    if (start == null) bad += "$style $level ${s.id}: ${o.end}, pas de « Montre-moi »"
                    else {
                        val lane = TutoChecks.laneOf(TutoChecks.fillRole(s))
                        val q = TutoChecks.inScene(start, TutoChecks.partsOf(s).first()) { x ->
                            val end = x.drums.steps - TutoChecks.fillEnd(s, target)
                            x.copy(drums = x.drums.copy(lanes = x.drums.lanes.mapIndexed { i, l ->
                                if (i != lane) l else l.copy(hits = l.hits + (end - 3 until end).associateWith { Hit() })
                            }))
                        }?.sanitized()
                        if (q == null || !TutoPlay.done(s, q, target, TutoPlay.base(s, o.base, q))) bad += "$style $level ${s.id}: 3 cases à la suite avant la fin, l'étape reste ouverte"
                    }
                }
                p = o.project
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        assertTrue("seen=$seen", seen >= 2)
    }
}
