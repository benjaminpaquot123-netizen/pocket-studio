package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot T01, VELO-3 (afro_house Pro, « le kick sur les 4 temps, doux et sans clic »: « Montre-moi » laid the kick at
 * 100 % and the step ticked with every hit loud). « Dans les tutos, l'étape qui parle de vélocité ne se valide que quand
 * j'ai vraiment réglé la vélocité demandée. » A drum step whose words ask its hits soft, on a line with no soft cell
 * of its own: « Montre-moi » lays them soft, it does not tick with them loud, and the panel says only the softness is missing.
 */
class T01SoftLaneTest {
    @Test
    fun aLaneAskedSoftWholeTicksOnlySoft() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (!s.check.startsWith("lane:") || !TutoChecks.softChecked(s, target)) continue
                    val line = target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s)) ?: continue
                    if (com.pocketstudio.model.StarterWizard.hits(line.pattern).values.any { it.velocity < TutoChecks.SOFT_LINE }) continue
                    checked++
                    val shown = TutoChecks.show(s, target.blank(), target)
                    if (shown == null || !TutoChecks.done(s, shown, target)) { failed += "$style/$level/${s.id}: « Montre-moi » does not tick"; continue }
                    val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                    val hits = shown.drums.lanes[lane].hits
                    if (hits.values.any { it.velocity > TutoChecks.SOFT_LINE }) failed += "$style/$level/${s.id}: « Montre-moi » lays loud hits"
                    val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { j, l ->
                        if (j != lane) l else l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) })
                    }))
                    if (TutoChecks.done(s, loud, target)) failed += "$style/$level/${s.id}: ticks at 100 %"
                    else if (!TutoChecks.onlySoftnessMissing(s, loud, target)) failed += "$style/$level/${s.id}: nothing says how to lower the strength"
                    else if (TutoChecks.softCellsLeft(s, loud, target).size != hits.size) failed += "$style/$level/${s.id}: the cells left loud are not all named"
                }
            }
        }
        assertTrue("no such step checked", checked >= 1)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }
}
