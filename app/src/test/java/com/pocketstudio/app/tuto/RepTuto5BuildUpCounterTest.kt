package com.pocketstudio.app.tuto

import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-TUTO-5, TUTOA-59 (deep house): the text says a part lasts 4 bars; the counter over the grid
 * (« Mesure 1/4 ») counts the drums' pattern of the part shown: 4 bars too, and the same in each step on that part.
 */
class RepTuto5BuildUpCounterTest {
    private val said = Regex("""(\d+) mesures""")

    /** The course played; at each step on a drums' part, the bars the grid counts. */
    private fun walk(style: String, level: TutoLevel, byHand: Boolean, wrong: MutableList<String>): Int {
        var seen = 0
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
            if (byHand && !TutoChecks.done(s, p, target)) {
                var g = 0
                while (g++ < 5) {
                    val need = TutoChecks.need(s, p, target) ?: break
                    p = TutoChecks.fulfil(need, s, p, target)?.first ?: break
                }
                val line = if (s.check.startsWith("lane:")) target.line(TutoChecks.argOf(s.check), s.part.split(',').map { it.trim() }.firstOrNull { it.isNotEmpty() }) else null
                if (line != null) TutoChecks.hint(s, target, p.drums.steps)?.let { (lane, _) ->
                    val theirs = StarterWizard.hits(line, p.drums.steps)
                    val q = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { k, l -> if (k == lane) l.copy(hits = l.hits + theirs) else l }))
                    if (TutoChecks.done(s, q, target)) p = q
                }
            }
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            val label = if (s.check.startsWith("part:")) s.check.removePrefix("part:").substringBeforeLast(':') else s.part.substringBefore(',').trim()
            val part = TutoChecks.partContent(p, label) ?: continue
            val text = s.textPro?.takeIf { level == TutoLevel.Pro && it.isNotEmpty() } ?: s.text
            val bars = part.drums.steps / p.stepsPerBar
            if (s.check.startsWith("part:")) said.find(text)?.groupValues?.get(1)?.toInt()?.let { n ->
                seen++
                if (bars != n) wrong += "$style/$level/${s.id} byHand=$byHand: « $n mesures » said, the grid counts $bars"
            }
            // The steps on that part later on (« Tom médium », the silence before the Drop): the same 4 bars.
            if (label == "Montée" && (s.check == "fill" || s.check == "gap")) {
                seen++
                if (bars != 4) wrong += "$style/$level/${s.id} byHand=$byHand: the grid counts $bars bars of the Montée"
            }
        }
        return seen
    }

    @Test
    fun theGridCountsTheBarsTheTextSays() {
        val wrong = mutableListOf<String>()
        var seen = 0
        for (level in TutoLevel.values()) for (hand in listOf(false, true)) seen += walk("deep_house", level, hand, wrong)
        assertTrue("nothing seen", seen >= 12)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
