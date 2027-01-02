package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L30-TUTO-2, TUTOB-66 (« ajoute quelques coups » ticked at the first hit, and no word of where): « Quand l'étape me
 * demande des coups, je vois combien et où, et elle ne se valide pas dès le premier. » Every "changed:drums:" step that
 * asks for hits, at both levels, says how many (a number, or « un coup ») and on which pad (« pad « … » », « pad des congas »); the count
 * is what the check waits for (Tour10L6VariationCountTest: ticked only with all n).
 */
class L30Tuto2HowManyHitsTest {
    private val count = Regex("""(\d+|deux|trois|quatre|cinq|six|sept|huit) (cases|coups)""")
    private val asks = Regex("""\b(coups|cases)\b""")
    /** The pad by its name on screen, or by the sound the course already calls it by (« le pad des congas »). */
    private val where = Regex("""pad (« |des |du |de )""")

    @Test
    fun aStepAskingHitsSaysHowManyAndWhere() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            for (c in TutoCourse.of(style)!!.chaptersFor(level)) for (s in c.steps) {
                if (!s.check.startsWith("changed:drums:")) continue
                val t = s.textFor(level)
                if (!asks.containsMatchIn(t)) continue
                seen++
                val n = count.find(t) != null
                val one = t.contains("un coup")
                if (!n && !one) bad += "$style $level ${s.id}: combien ? « $t »"
                if (!where.containsMatchIn(t)) bad += "$style $level ${s.id}: où ? « $t »"
            }
        }
        assertTrue("nothing seen", seen > 0)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
