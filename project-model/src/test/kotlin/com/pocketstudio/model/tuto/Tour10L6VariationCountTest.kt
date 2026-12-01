package com.pocketstudio.model.tuto

import com.pocketstudio.model.Hit
import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, lot L6, V2 (tester's G2, « compte-faux », house Facile ch. 12 « variation »: « pad « Shaker », touche 4
 * cases » ticked at 1 of 4). Acceptance: « Une étape qui demande n cases n'est cochée qu'avec les n cases, et
 * « Montre-moi » les pose toutes. » Every "changed:drums:" step whose words count cells, at both levels.
 */
class Tour10L6VariationCountTest {
    private val count = Regex("""(\d+|deux|trois|quatre|cinq|six|sept|huit) (cases|coups)""")
    private val words = mapOf("deux" to 2, "trois" to 3, "quatre" to 4, "cinq" to 5, "six" to 6, "sept" to 7, "huit" to 8)

    @Test
    fun aVariationAskingNCellsTicksOnlyWithN() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            var p = target.blank()
            for (c in TutoCourse.of(style)!!.chaptersFor(level)) for (s in c.steps.filterNot { it.manual || it.listening || it.check == "shared" }) {
                val from = p
                val o = TutoPlay.play(s, p, target, level)
                p = o.project
                if (!s.check.startsWith("changed:drums:") || o.end != End.Done || s.target.isBlank()) continue
                val n = count.findAll(s.textFor(level)).mapNotNull { it.groupValues[1].toIntOrNull() ?: words[it.groupValues[1]] }.maxOrNull() ?: continue
                if (n < 2) continue
                seen++
                val label = s.check.removePrefix("changed:drums:")
                val lane = TutoChecks.laneOf(s.target)
                val start = o.before ?: from
                val base = TutoPlay.base(s, o.base, start)
                val i = TutoChecks.sceneLabelled(start, label)
                val had = TutoChecks.sceneAt(start, i).drums.lanes[lane].hits.keys
                val laid = TutoChecks.sceneAt(o.project, i).drums.lanes[lane].hits.keys - had
                if (laid.size < n) bad += "$style $level ${s.id}: « Montre-moi » pose ${laid.size} sur $n"
                val free = (0 until TutoChecks.sceneAt(start, i).drums.steps).filter { it !in had }
                val short = TutoChecks.inScene(start, label) { q ->
                    q.copy(drums = q.drums.copy(lanes = q.drums.lanes.mapIndexed { l, x -> if (l != lane) x else x.copy(hits = x.hits + free.take(n - 1).associateWith { Hit() }) }))
                }!!
                if (TutoPlay.done(s, short, target, base)) bad += "$style $level ${s.id}: cochée à ${n - 1} sur $n"
            }
        }
        assertTrue("nothing seen", seen > 0)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
