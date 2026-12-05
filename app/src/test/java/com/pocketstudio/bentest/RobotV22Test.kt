package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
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
}
