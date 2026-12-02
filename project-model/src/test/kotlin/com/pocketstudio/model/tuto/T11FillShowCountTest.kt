package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11 (seat Bc, synthwave chap. 12, « fill »): « Montre-moi allume autant de cases que l'étape en demande (3). »
 * It lit the whole last beat (4 cells) under words asking for 3. Every fill step whose words count its cells: the
 * demonstration adds that many hits on its pad, on the song the steps before it made.
 */
class T11FillShowCountTest {
    private val counted = Regex("""(\d+) cases""")

    @Test
    fun theDemoLightsTheCellsTheWordsCount() {
        val wrong = ArrayList<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
                var p: Project = target.blank()
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    val n = counted.find(s.textFor(level))?.groupValues?.get(1)?.toInt()
                    // A tom fill (a run of cells, not the « Roulement » of one cell).
                    if (s.check == "fill" && n != null && "Roulement" !in s.textFor(level) && TutoChecks.fillRole(s) != "snare" && !TutoChecks.done(s, p, target)) {
                        val shown = TutoChecks.show(s, p, target, level)
                        if (shown != null) {
                            fun hits(q: Project) = q.allScenes.sumOf { sc -> TutoChecks.lanesOf(TutoChecks.fillRole(s), target).sumOf { sc.drums.lanes.getOrNull(it)?.hits?.size ?: 0 } }
                            val added = hits(shown) - hits(p)
                            if (added != n) wrong += "$style/$level/${s.id}: $added cells lit, the words ask $n"
                            checked++
                        }
                    }
                    if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
                }
            }
        }
        assertTrue("checked $checked", checked >= 4)
        assertEquals(emptyList<String>(), wrong)
    }
}
