package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * ROBOT-V22 (v21's report, 2026-12-05: 67 passed, 10 failed, 1 inconclusive). Grime was inconclusive: the app went to
 * the background during the test. The robot brings the app back and plays the test again, once.
 */
class RobotV22Test {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun passer(c: Carnet, etapes: List<Etape>, avant: (Etape, Boolean) -> Unit = { _, _ -> }) =
        Passage(c, etapes, crashText = { null }, avant = avant).run { }

    /** R4: an exit from the app during a test: the way back runs, the test is played again once and its light is the second try's. */
    @Test
    fun aTestCutByAnExitIsPlayedAgainOnce() {
        val c = Carnet(tmp.newFile())
        var essais = 0
        val retours = ArrayList<Boolean>()
        val t = Etape("grime", "grime", 60_000) {
            if (essais++ == 0) c.add(Carnet.FAUSSE, "grime", "sortie de l'appli (3 s)")
            c.add(Carnet.FEU, "grime", "vert;")
            "fait"
        }
        passer(c, listOf(t)) { _, rate -> retours += rate }
        val lines = c.lines()
        assertEquals(2, essais)
        assertEquals(2, lines.count { it.step == "grime" && it.kind == Carnet.DEBUT })
        assertEquals(1, lines.count { it.step == "grime" && it.kind == Carnet.NOTE && it.text == Reprise.REJOUEE_SORTIE })
        assertEquals("the second try goes back to the studio first", listOf(false, true), retours)
        assertEquals(Feu.VERT, Rapport.feux(lines, listOf(t))["grime"])
    }

    /** R4: cut again on its second try: grey, never a third try. */
    @Test
    fun aTestCutTwiceStaysGreyAndIsNotPlayedAThirdTime() {
        val c = Carnet(tmp.newFile())
        var essais = 0
        val t = Etape("grime", "grime", 60_000) {
            essais++
            c.add(Carnet.FAUSSE, "grime", "sortie de l'appli (3 s)")
            "fait"
        }
        passer(c, listOf(t))
        assertEquals(2, essais)
        assertEquals(Feu.GRIS, Rapport.feux(c.lines(), listOf(t))["grime"])
    }

    /** R5: every title shown in BenStudio Test is a short French sentence: no « Correctif X : », no fix code, no id. */
    @Test
    fun theTitlesAreClearFrenchSentences() {
        val tous = Scenarios.liste(Scenarios.TOUS) + ScenariosV19.CONTROLES
        val code = Regex("""\b([A-Z]{1,4}[0-9]+|[A-Z0-9]+-[A-Za-z0-9]+|mo[0-9]+|[A-Za-z]+-v[0-9]+)\b""")
        for (s in tous) {
            assertFalse(s.label, s.label.startsWith("Correctif") || s.label.startsWith("Partie 1"))
            assertFalse(s.label, code.containsMatchIn(s.label) || s.label.contains('_'))
            assertTrue(s.label, s.label.first().isUpperCase() || !s.label.first().isLetter())
        }
        // The ids and the codes behind them stay: old reports and logbooks are read again.
        assertEquals(listOf("REV-73"), ScenariosV19.DEFAUTS["v19_fix_rev_73"])
        assertEquals(listOf("P-g15"), ScenariosV15.DEFAUTS["v15_fix_p_g15"])
        assertTrue(ScenariosTour10.DEFAUTS.values.all { it.single().isNotBlank() })
        val feux = emptyMap<String, Feu?>()
        assertFalse(Retest.texteCorrectifs(feux).startsWith("Correctif"))
        assertFalse(Retest.texteCorrectifsV15(feux).contains("v15"))
        assertFalse(Retest.GROUPES.any { it.startsWith("Correctifs") || it.contains("Tour 10") })
    }
}
