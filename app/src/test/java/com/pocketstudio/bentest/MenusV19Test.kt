package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertTextContains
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

    private val vieux = listOf("v11", "v15", "v16", "v17", "v18", "tour 10")

    private fun noOldVersion() {
        for (v in vieux) {
            val hits = compose.onAllNodesWithText(v, substring = true, ignoreCase = true).fetchSemanticsNodes()
            assertTrue("« $v » still on the home", hits.isEmpty())
        }
    }

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): each pack says its subject and where it is; no other menu, no old version. */
    @Test
    fun theHomeSaysWhyWhatIsLeftAndHasOneMainButton() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_titre").assertTextContains(BenTestVersion.TITRE) // lot C: was « BenStudio Test v20 »
        compose.seulementLesPaquets()
        PaquetsListe.TOUS.forEach { p ->
            compose.onAllNodesWithText(p.sujet, substring = true).fetchSemanticsNodes().let { assertTrue(p.sujet, it.isNotEmpty()) }
            compose.onNodeWithTag("bentest_paquet_${p.numero}_avancement").assertTextContains("0 sur ${p.ids.size}", substring = true)
        }
        noOldVersion()
    }

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): starting over is one pack's, and still asks first. */
    @Test
    fun theFreshStartStaysAndAsksFirst() {
        val ids = EssaiPaquets.MAIN.take(2)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)), EssaiPaquets.tout(ids))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        assertTrue("asked first", e.refaits.isEmpty())
        compose.onNodeWithTag("bentest_refaire").performClick()
        assertEquals(listOf(1), e.refaits)
    }

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): what is left is counted on each pack, the ❌ only when there are some. */
    @Test
    fun whatIsLeftIsCountedAndTheRatesButtonOnlyWhenSome() {
        val ids = EssaiPaquets.MAIN.take(4)
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)), EssaiPaquets.tout(ids.take(1)) + EssaiPaquets.tout(ids.subList(1, 3), Recette.Reponse.NON))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextContains("3 sur 4 · 2 ❌", substring = true)
        e.reponses = Robot.Reponses(mapOf(ids[0] to Recette.Note(Recette.Reponse.OUI)))
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_paquet_1_avancement").assertTextContains("1 sur 4", substring = true)
        assertTrue("no ❌, none said", compose.onAllNodesWithText("❌", substring = true).fetchSemanticsNodes().isEmpty())
    }

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): everything done, each pack says « Fait ». */
    @Test
    fun everythingDoneIsSaid() {
        val e = EssaiPaquets(PaquetsListe.TOUS, EssaiPaquets.tout(PaquetsListe.TOUS.flatMap { it.ids }))
        compose.setContent { e.Ecran() }
        PaquetsListe.TOUS.forEach { compose.onNodeWithTag("bentest_paquet_${it.numero}_fait").assertTextContains("Fait", substring = true) }
    }
}
