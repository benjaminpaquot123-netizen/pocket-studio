package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V2-319: « Je choisis de faire mon premier morceau avec le Guide : l'écran suivant dit que le Guide m'accompagne. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26WizardGuideTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    @Test
    fun myFirstSongSaysTheGuideComesAlong() {
        h.start(simple = true, firstLaunch = true)
        h.awaitTag("welcome_guided")
        compose.onNodeWithTag("welcome_guided").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("mode_card_simple").performScrollTo().performClick()
        h.awaitTag("wizard")
        compose.onNodeWithTag("wizard_with_guide").assertIsDisplayed()
    }

    @Test
    fun theAssistantOnItsOwnSaysNothingOfTheGuide() {
        h.start(simple = true)
        compose.runOnIdle {
            androidx.lifecycle.ViewModelProvider(compose.activity)[SoundLibraryViewModel::class.java].openWizard()
        }
        h.awaitTag("wizard")
        compose.onNodeWithTag("wizard_with_guide").assertDoesNotExist()
    }
}
