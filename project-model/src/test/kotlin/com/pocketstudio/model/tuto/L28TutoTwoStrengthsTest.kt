package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28-TUTO-1, SONS-16 (retro_techno Pro, « les charleys fermés à deux forces »: the words ask for two strengths
 * without the word « doux », and the step ticked with every hat at 100 %). « Quand le tuto demande une frappe sur deux
 * plus douce, il ne valide pas tant que tout est à 100 % et me dit comment baisser la force. »
 */
class L28TutoTwoStrengthsTest {
    @Test
    fun aStepAskingTwoStrengthsDoesNotTickWithEveryHitLoud() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
                for ((i, s) in all.withIndex()) {
                    if (!s.check.startsWith("lane:") || !Regex("""deux forces""", RegexOption.IGNORE_CASE).containsMatchIn(s.textFor(level))) continue
                    if (all.drop(i + 1).any { it.check == "velocity:" + TutoChecks.argOf(s.check) }) continue
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) continue
                    val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                    val soft = shown.drums.lanes[lane].hits.filterValues { it.velocity < TutoChecks.SOFT_LINE }.keys
                    if (soft.isEmpty()) continue
                    val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { j, l ->
                        if (j != lane) l else l.copy(hits = l.hits.mapValues { (k, h) -> if (k in soft) h.copy(velocity = 1f) else h })
                    }))
                    checked++
                    if (TutoChecks.done(s, loud, target)) failed += "$style/$level/${s.id}: ticks at 100 %"
                    else if (!TutoChecks.onlySoftnessMissing(s, loud, target)) failed += "$style/$level/${s.id}: nothing says how to lower the strength"
                }
            }
        }
        assertTrue("no « deux forces » step checked", checked >= 2)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }
}
