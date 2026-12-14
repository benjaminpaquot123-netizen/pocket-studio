package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertTextContains
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot MENUS-V19 (Benjamin, 2026-12-05: « Refais tous les menus à l'entrée pour être sûr que tout est clair. Pourquoi
 * tester, qu'est-ce qui reste, parce qu'il y a trop de menus. »): the home says why, what is left, has one main
 * button, and keeps the other tests in a folded « Autres tests ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class MenusV19Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val autres = listOf("bentest_tout", "bentest_scenarios", "bentest_oreille", "bentest_guides", "bentest_micro", "bentest_lancer", "bentest_retest")
    private val partis = listOf("bentest_partie1", "bentest_partie2", "bentest_scenarios_complets", "bentest_correctifs")
    private val vieux = listOf("v11", "v15", "v16", "v17", "v18", "0.22", "tour 10")

    private fun noOldVersion() {
        for (v in vieux) {
            val hits = compose.onAllNodesWithText(v, substring = true, ignoreCase = true).fetchSemanticsNodes()
            assertTrue("« $v » still on the home", hits.isEmpty())
        }
    }

    @Test
    fun theHomeSaysWhyWhatIsLeftAndHasOneMainButton() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_titre").assertTextContains(BenTestVersion.TITRE) // lot C: was « BenStudio Test v20 »
        compose.onNodeWithTag("bentest_pourquoi").assertTextContains("robot", substring = true)
        compose.onNodeWithTag("bentest_pourquoi").assertTextContains("rapport", substring = true)
        compose.onNodeWithTag("bentest_reste").assertExists()
        compose.onNodeWithTag("bentest_controler").assertExists()
        compose.onNodeWithTag("bentest_controler_prepa").assertTextContains("chargeur", substring = true)
        // Folded by default: the other tests are not on the screen.
        compose.onNodeWithTag("bentest_autres").assertExists()
        autres.forEach { compose.onNodeWithTag(it).assertDoesNotExist() }
        (partis).forEach { compose.onNodeWithTag(it).assertDoesNotExist() }
        noOldVersion()
        // Unfolded: each other test, still none of the gone ones, no old version.
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        autres.forEach { compose.onNodeWithTag(it).assertExists() }
        partis.forEach { compose.onNodeWithTag(it).assertDoesNotExist() }
        noOldVersion()
        // The report stays, at the bottom (lot C, MenuUniqueTest: « Générer le rapport » replaces bentest_envoyer_maintenant).
        compose.onNodeWithTag("bentest_generer_rapport").assertExists()
    }

    /** Once something was played, « Tout recommencer » is at the home's bottom and asks first. */
    @Test
    fun theFreshStartStaysAndAsksFirst() {
        compose.setContent { BenTestScreen(Robot.Etat(joues = 3), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_recommencer").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_effacer").assertExists()
    }

    /** « Ce qui reste » counts with Retest's own sums; the main button plays « Contrôler puis découvrir »; ratés only when some. */
    @Test
    fun whatIsLeftIsCountedAndTheRatesButtonOnlyWhenSome() {
        val check = Retest.CONTROLES.first()
        val candidats = listOf(
            Robot.Candidat(check, "Contrôle", Feu.ROUGE, true),
            Robot.Candidat("style_neuf_a", "Neuf A", null, false, "Styles"),
            Robot.Candidat("style_neuf_b", "Neuf B", null, false, "Styles"),
            Robot.Candidat("latence", "Latence", Feu.VERT, false, "Autres"),
        )
        var launched: Set<String>? = null
        var rates by mutableStateOf(3)
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(startRetest = { launched = it }), candidats, rates = rates) }
        val ids = candidats.map { it.id }
        val feux = candidats.associate { it.id to it.feu }
        compose.onNodeWithTag("bentest_reste_controler").assertTextContains("1 correction", substring = true)
        compose.onNodeWithTag("bentest_reste_jamais").assertTextContains("2 scénarios jamais joués", substring = true)
        compose.onNodeWithTag("bentest_reste_rates").assertTextContains("3 ratés", substring = true)
        compose.onNodeWithTag("bentest_reste_fini").assertDoesNotExist()
        compose.onNodeWithTag("bentest_rates").assertExists()
        compose.onNodeWithTag("bentest_controler").performScrollTo().performClick()
        assertEquals(Retest.controlerPuisDecouvrir(ids, feux), launched)
        rates = 0
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_rates").assertDoesNotExist()
    }

    @Test
    fun everythingDoneIsSaid() {
        val candidats = Retest.CONTROLES.map { Robot.Candidat(it, it, Feu.VERT, false) } + Robot.Candidat("latence", "Latence", Feu.VERT, false, "Autres")
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(), candidats, rates = 0) }
        compose.onNodeWithTag("bentest_reste_fini").assertTextContains("Tout est fait", substring = true)
        compose.onNodeWithTag("bentest_rates").assertDoesNotExist()
        compose.onNodeWithTag("bentest_controler").assertExists()
    }
}
