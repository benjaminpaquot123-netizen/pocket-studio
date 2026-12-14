package com.pocketstudio.app.library

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot UI-RESTES, CS-G1 (tour 13, compo simple/pro: « une durée "environ 3 min" proposée au départ d'un projet neuf »):
 * a techno song offered « Court ~50 s » or « Complet ~5 min », nothing in between. A third choice, about 3 minutes,
 * picked and heard in the song's length.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class WizardMediumLengthTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTechnoSongOffersAboutThreeMinutes() {
        I18n.lang = Lang.FR
        val style = StarterWizard.style("retro_techno")!!
        val ui = WizardUi(true, 0, style.id, emptyMap(), StarterWizard.Mood.Dark, emptyMap())
        var picked = 0
        compose.setContent {
            PocketStudioTheme {
                WizardScreen(
                    ui.copy(step = ui.steps.indexOf(StarterWizard.Step.Mood)), PacksUi(IndexState.Unavailable), null,
                    WizardActions(setMedium = { picked++ }),
                )
            }
        }
        compose.onNodeWithTag("wizard_length_medium").performScrollTo()
        compose.onNodeWithTag("wizard_length_medium").performClick()
        assertEquals(1, picked)
        // The song made with it lasts about 3 minutes (2:30 to 3:30), not the 5 of « Complet ».
        val medium = ui.copy(medium = true)
        val seconds = StarterWizard.songSeconds(medium.style!!, medium.plan)
        assertTrue("medium song: $seconds s", seconds in 150.0..215.0)
        assertTrue("full song stays long: ${StarterWizard.songSeconds(ui.style!!, ui.plan)} s", StarterWizard.songSeconds(ui.style!!, ui.plan) > 240.0)
    }

    @Test
    fun aShortStyleHasNoMiddleChoice() {
        I18n.lang = Lang.FR
        // A family already about 3 minutes long (house): « Complet » is the 3 minutes, no third card.
        val style = StarterWizard.STYLES.first { !com.pocketstudio.model.SongShape.isLong(it) }
        val ui = WizardUi(true, 0, style.id, emptyMap(), StarterWizard.Mood.Dark, emptyMap())
        compose.setContent {
            PocketStudioTheme { WizardScreen(ui.copy(step = ui.steps.indexOf(StarterWizard.Step.Mood)), PacksUi(IndexState.Unavailable), null, WizardActions()) }
        }
        assertTrue(compose.onAllNodesWithTag("wizard_length_medium").fetchSemanticsNodes().isEmpty())
        assertTrue(StarterWizard.songSeconds(ui.style!!, ui.plan) <= 215.0)
    }
}
