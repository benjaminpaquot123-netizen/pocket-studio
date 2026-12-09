package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot H (Benjamin's v24 run, 2026-12-09):
 * - H1 « Pour revenir au menu principal je dois cliquer sur Tout recommencer, pas le choix. »
 * - H3 in « tout tester »'s report, steps with a red light were marked « ✅ réussie ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class LotHBenTestTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    /** H3: a step that ended but whose light is red is never « ✅ réussie », and the verdict counts it as failed. */
    @Test
    fun aRedLightIsNeverASuccess() {
        val steps = listOf(Etape("a", "Étape A", 1_000) { "ok" }, Etape("b", "Étape B", 1_000) { "ok" })
        val lines = listOf(
            l(Carnet.DEBUT, "a"), l(Carnet.FEU, "a", "vert;fait"), l(Carnet.REUSSI, "a", "ok"),
            l(Carnet.DEBUT, "b"), l(Carnet.FEU, "b", "rouge;la lecture ne part pas"), l(Carnet.REUSSI, "b", "fini"),
        )
        for (tout in listOf(false, true)) {
            val md = Rapport.markdown(lines, steps, emptyList(), tout = tout)
            val rowB = md.lines().first { it.startsWith("| Étape B") }
            assertFalse(rowB, "✅" in rowB)
            assertFalse(rowB, "réussie" in rowB)
            assertTrue(md.lines().first { it.startsWith("| Étape A") }, "✅ réussie" in md.lines().first { it.startsWith("| Étape A") })
        }
        assertEquals("1 réussie, 1 ratée, 0 plantage", Rapport.bilan(lines, steps).verdict())
    }

    /** H1: after a run (verdict shown), « Retour au menu » brings the home back in one touch, nothing erased. */
    @Test
    fun theMenuIsOneTouchAwayAfterARun() {
        var menu = 0
        var reset = 0
        val actions = BenTestActions(menu = { menu++ }, reset = { reset++ })
        compose.setContent { BenTestScreen(Robot.Etat(verdict = "1 réussie, 0 ratée, 0 plantage", joues = 3), emptyList(), actions) }
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        assertEquals(1, menu)
        assertEquals(0, reset)
    }

    /** H1: the same in a part over and in a run stopped in a test. */
    @Test
    fun theMenuIsThereOnAPartOverAndAStoppedRun() {
        var e by mutableStateOf(Robot.Etat(partieFinie = "Partie 1", joues = 50))
        var menu = 0
        compose.setContent { BenTestScreen(e, emptyList(), BenTestActions(menu = { menu++ })) }
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        e = Robot.Etat(interrompu = "Étape B", joues = 2)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_retour_menu").performScrollTo().performClick()
        assertEquals(2, menu)
    }

    /** H1: the robot's home after « Retour au menu »: no verdict, no part over, nothing stopped; what was played stays. */
    @Test
    fun backToTheMenuKeepsWhatWasPlayed() {
        val fin = Robot.Etat(verdict = "v", partieFinie = "Partie 2", interrompu = "x", joues = 7, aRejouer = 1, passage = "tout")
        val menu = Robot.auMenu(fin)
        assertNull(menu.verdict)
        assertNull(menu.partieFinie)
        assertNull(menu.interrompu)
        assertEquals(7, menu.joues)
        assertEquals(1, menu.aRejouer)
        assertEquals("tout", menu.passage)
        // The logbook unchanged since the touch: the home stays the menu when the screen opens again.
        assertTrue(Robot.resteAuMenu(marque = 12, lignes = 12))
        assertFalse(Robot.resteAuMenu(marque = 12, lignes = 13))
        assertFalse(Robot.resteAuMenu(marque = null, lignes = 12))
    }
}
