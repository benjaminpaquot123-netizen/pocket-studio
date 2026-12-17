package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot C « BenStudio Test final » (promise 2026-12-08, docs/PROMESSES.md): one menu at the entry, the reprise totale's
 * checklist by parts of 50 kept across stops, one « Générer le rapport » at the bottom, v23 and its changelog.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MenuUniqueTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val vieux = Regex("v1[0-9]\\b|v2[0-2]\\b|tour 10", RegexOption.IGNORE_CASE)

    private fun textes(): List<String> = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { n ->
        (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: "").trim()
    }.filter { it.isNotEmpty() }

    private fun tousLesTextes(): List<String> = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
        n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
    }

    private fun unSeulMenu() {
        val t = textes()
        assertEquals("no entry twice: $t", t.size, t.toSet().size)
        tousLesTextes().forEach { assertFalse("old version « $it »", vieux.containsMatchIn(it)) }
        val generer = compose.onAllNodesWithText("Générer le rapport").fetchSemanticsNodes()
        assertEquals("one « Générer le rapport »", 1, generer.size)
        listOf("bentest_envoyer", "bentest_envoyer_partie", "bentest_envoyer_maintenant").forEach { compose.onNodeWithTag(it).assertDoesNotExist() }
        assertTrue(compose.onAllNodesWithText("Envoyer le rapport", substring = true).fetchSemanticsNodes().isEmpty())
    }

    /** D1: one menu at the entry: v23, the recette's parts, the robot's tests once each, no old menu (folded or not). */
    @Test
    fun oneMenuAtTheEntry() {
        compose.setContent { BenTestScreen(Robot.Etat(joues = 3), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_titre").assertTextContains(BenTestVersion.TITRE)
        compose.onNodeWithTag("bentest_recette").assertExists()
        Recette.parties().indices.forEach { compose.onNodeWithTag("bentest_recette_partie_${it + 1}").assertExists() }
        // Lot BOUTONS-V37 folds « Autres tests » again (it replaces MENU-TEST-1215's M1, no fold): unfolded, still one menu.
        unSeulMenu()
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        unSeulMenu()
    }

    /** D4: « Générer le rapport » is the only report button, in every state (running, a part over, a verdict, stopped). */
    @Test
    fun oneReportButtonInEveryState() {
        var sent = 0
        var etat by mutableStateOf(Robot.Etat(running = true, step = "Test 5", numero = 5, total = 30))
        compose.setContent { BenTestScreen(etat, emptyList(), BenTestActions(send = { sent++ })) }
        for (e in listOf(
            Robot.Etat(running = true, step = "Test 5", numero = 5, total = 30),
            Robot.Etat(partieFinie = "Partie 1 sur 8 finie", joues = 30, passage = Robot.TOUT),
            Robot.Etat(verdict = "5 verts, 0 orange, 0 rouge", passage = Robot.TOUT),
            Robot.Etat(interrompu = "Test 84", joues = 83, passage = Robot.TOUT),
            Robot.Etat(),
        )) {
            etat = e
            compose.waitForIdle()
            unSeulMenu()
            compose.onNodeWithTag("bentest_generer_rapport").performScrollTo().performClick()
        }
        assertEquals(5, sent)
    }

    /**
     * D2 and D3 on the screen: a part opens on its first control not done; ✅ goes to the next; « Retour au menu » keeps it.
     * Lot H, H2 replaces « the next control » with « the next control Benjamin judges »: the robot's own are skipped.
     */
    @Test
    fun aPartShowsTheGestureAndWhatShouldHappen() {
        val p1 = Recette.parties()[0].filterNot { RecetteRobot.automatique(it) }
        val notes = mutableMapOf<String, Recette.Note>(p1[0].id to Recette.Note(Recette.Reponse.OUI))
        var vues by mutableStateOf(notes.toMap())
        compose.setContent {
            BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(noter = { id, r -> notes[id] = Recette.Note(r); vues = notes.toMap() }), notes = vues)
        }
        compose.onNodeWithTag("bentest_recette_partie_1").assertTextContains("1 sur 50 faits", substring = true)
        compose.onNodeWithTag("bentest_recette_partie_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_recette_geste").assertTextContains(p1[1].geste, substring = true)
        compose.onNodeWithTag("bentest_recette_attendu").assertTextContains(p1[1].attendu, substring = true)
        compose.onNodeWithTag("bentest_recette_oui").performClick()
        assertEquals(Recette.Reponse.OUI, notes[p1[1].id]?.reponse)
        compose.onNodeWithTag("bentest_recette_geste").assertTextContains(p1[2].geste, substring = true)
        compose.onNodeWithTag("bentest_recette_non").performClick()
        assertEquals(Recette.Reponse.NON, notes[p1[2].id]?.reponse)
        compose.onNodeWithTag("bentest_recette_passer").performClick()
        assertEquals(Recette.Reponse.PASSE, notes[p1[3].id]?.reponse)
        compose.onNodeWithTag("bentest_recette_retour").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_recette_partie_1").assertTextContains("4 sur 50 faits", substring = true)
        compose.onNodeWithTag("bentest_generer_rapport").assertExists()
    }

    /** D2: a waiting gêne says so. */
    @Test
    fun aWaitingControlIsMarked() {
        val parties = Recette.parties()
        val i = parties.indexOfFirst { p -> p.any { it.enAttente } }
        val p = parties[i]
        val notes = p.takeWhile { !it.enAttente }.associate { it.id to Recette.Note(Recette.Reponse.OUI) }
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(), notes = notes) }
        compose.onNodeWithTag("bentest_recette_partie_${i + 1}").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_recette_en_attente").assertTextContains("en attente", substring = true)
        assertNotNull(p.first { it.enAttente })
    }
}
