package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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

    /** D1, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): one menu at the entry, and it is the packs. */
    @Test
    fun oneMenuAtTheEntry() {
        compose.setContent { BenTestScreen(Robot.Etat(joues = 3), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_titre").assertTextContains(BenTestVersion.TITRE)
        compose.seulementLesPaquets()
        unSeulMenu()
    }

    /** D4, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les vert »): one report button, on the home, whatever happened before; while the robot plays, only its pack is there. */
    @Test
    fun oneReportButtonInEveryState() {
        val e = EssaiPaquets(PaquetsListe.TOUS, EssaiPaquets.tout(PaquetsListe.TOUS[1].ids))
        compose.setContent { e.Ecran() }
        for (etat in listOf(
            Robot.Etat(partieFinie = "Partie 1 sur 8 finie", joues = 30, passage = Robot.TOUT),
            Robot.Etat(verdict = "5 verts, 0 orange, 0 rouge", passage = Robot.TOUT),
            Robot.Etat(interrompu = "Test 84", joues = 83, passage = Robot.TOUT),
            Robot.Etat(),
        )) {
            e.etat = etat
            compose.waitForIdle()
            unSeulMenu()
            compose.onNodeWithTag("bentest_generer_rapport").performScrollTo().performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("bentest_rapport_envoyer").performClick()
            compose.waitForIdle()
        }
        assertEquals(4, e.envois)
        e.etat = Robot.Etat(running = true, step = "Test 5", numero = 5, total = 30, paquet = 1)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_generer_rapport").assertDoesNotExist()
        compose.onNodeWithTag("bentest_arreter").assertExists()
    }

    /** D2 and D3, Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): a pack opens on its first question not answered; ✅, ❌ and « Passer » go to the next; the way back keeps them. */
    @Test
    fun aPartShowsTheGestureAndWhatShouldHappen() {
        val main = EssaiPaquets.MAIN.take(6)
        fun geste(i: Int) = compose.onNodeWithTag("bentest_geste").assertTextContains(Paquets.controle(main[i])!!.geste, substring = true)
        fun toucher(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, main)), EssaiPaquets.tout(main.take(1)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextContains("1 sur 6", substring = true)
        toucher("bentest_paquet_1")
        geste(1)
        compose.onNodeWithTag("bentest_attendu").assertTextContains(Paquets.controle(main[1])!!.attendu, substring = true)
        toucher("bentest_oui")
        geste(2)
        toucher("bentest_non")
        geste(3)
        toucher("bentest_passer")
        geste(4)
        assertEquals(
            listOf(Recette.Reponse.OUI, Recette.Reponse.NON, Recette.Reponse.PASSE),
            main.subList(1, 4).map { e.note(it)?.reponse },
        )
        toucher("bentest_retour")
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextContains("4 sur 6", substring = true)
        compose.onNodeWithTag("bentest_generer_rapport").assertExists()
    }

    /** D2: a control still waiting for its values says so when it is asked by hand. */
    @Test
    fun aWaitingControlIsMarked() {
        val c = RecetteReprise.CONTROLES.first { it.enAttente && !RecetteRobot.automatique(it) }
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, listOf(c.id))))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_raison").assertTextContains("en attente", substring = true)
    }
}
