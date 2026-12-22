package com.pocketstudio.bentest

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

    private fun ouvrir(candidats: List<Robot.Candidat> = emptyList()) =
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(), candidats) }

    @Test
    fun theHomeNamesEveryTestThatNeedsTheBigFont() {
        assertTrue(demandent.map { it.id }.toString(), demandent.size >= 6)
        ouvrir()
        val texte = compose.onNodeWithTag("bentest_police").performScrollTo()
        demandent.forEach { texte.assertTextContains(Scenarios.phrase(Scenarios.clair(it.label)), substring = true) }
        texte.assertTextContains("Taille de la police au maximum", substring = true)
        // The checklist's control that Benjamin judges himself (DIALOG-14) needs it too.
        texte.assertTextContains("un dossier de sons", substring = true)
    }

    @Test
    fun theRetestListNamesTheTickedOnesOnly() {
        val grand = demandent.first()
        val autre = Scenarios.TOUTES.first { it !in demandent }
        ouvrir(listOf(Robot.Candidat(grand.id, grand.label, null, true, ""), Robot.Candidat(autre.id, autre.label, null, true, "")))
        compose.onNodeWithTag("bentest_autres").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_retest").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_police").performScrollTo().assertTextContains(Scenarios.phrase(Scenarios.clair(grand.label)), substring = true)
        compose.onNodeWithTag("bentest_retest_${grand.id}").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_police").assertDoesNotExist()
    }

    /** Garde: with the big font already set, nothing goes grey for it, so nothing is said. */
    @Test
    fun withTheBigFontNothingIsSaid() {
        RuntimeEnvironment.setFontScale(1.3f)
        ouvrir()
        compose.onNodeWithTag("bentest_police").assertDoesNotExist()
    }
}
