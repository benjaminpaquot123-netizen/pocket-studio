package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * V25-07: « Téléphone en police normale : avant de partir, le robot dit à Benjamin quels tests demandent la grande
 * police ; aucun ne finit gris sans avoir été annoncé. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepRobotPoliceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** What a run in the normal font leaves grey: the recipes whose steps ask for the big font. */
    private val demandent = Scenarios.TOUTES.filter { s -> s.geste.orEmpty().substringAfter('|').split(';').any { it.trim() == "grand" } }

    private fun ouvrir(ids: List<String>) {
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        joues = e.joues
    }

    private var joues: List<Pair<Int, List<String>>> = emptyList()

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): said in the pack that holds them, before they are played. */
    @Test
    fun thePackNamesEveryTestThatNeedsTheBigFont() {
        assertTrue(demandent.map { it.id }.toString(), demandent.size >= 6)
        val offerts = PaquetsListe.TOUS.flatMap { it.ids }.toSet()
        assertTrue("the packs hold some", demandent.any { it.id in offerts })
        ouvrir(demandent.map { it.id })
        val texte = compose.onNodeWithTag("bentest_police").performScrollTo()
        demandent.forEach { texte.assertTextContains(Scenarios.phrase(Scenarios.clair(it.label)), substring = true) }
        texte.assertTextContains("Taille de la police au maximum", substring = true)
        assertTrue("none played in the normal font", joues.isEmpty())
    }

    /** The pack's own only: a check of another pack is not named. */
    @Test
    fun thePackNamesItsOwnOnly() {
        val (grand, autre) = demandent
        ouvrir(listOf(grand.id))
        compose.onNodeWithTag("bentest_police").performScrollTo().assertTextContains(Scenarios.phrase(Scenarios.clair(grand.label)), substring = true)
        assertTrue(compose.onAllNodesWithText(Scenarios.phrase(Scenarios.clair(autre.label)), substring = true).fetchSemanticsNodes().isEmpty())
    }

    /** Garde: with the big font already set, nothing goes grey for it, so nothing is said and they are played. */
    @Test
    fun withTheBigFontNothingIsSaid() {
        RuntimeEnvironment.setFontScale(1.3f)
        ouvrir(demandent.map { it.id })
        compose.onNodeWithTag("bentest_police").assertDoesNotExist()
        assertEquals(1, joues.size)
    }
}
