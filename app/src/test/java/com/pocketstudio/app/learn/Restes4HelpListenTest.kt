package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.Help
import com.pocketstudio.ui.HelpDialog
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.LocalHelpListen
import com.pocketstudio.ui.LocalHelpPlaying
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DIALOG-09 (lot RESTES-4): « Quand je touche ▶ Écouter un exemple dans une aide, l'exemple joue tout de suite et le
 * bouton montre qu'il joue. » The help stays open where the example was asked for (it used to close and open the
 * glossary's page instead).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Restes4HelpListenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theHelpStaysOpenWhenItsExampleIsAskedFor() {
        compose.setContent {
            PocketStudioTheme {
                LearnLayer { HelpDot(Help("Kick", "La grosse caisse.")) }
            }
        }
        compose.onNodeWithTag("help_Kick").performClick()
        compose.onNodeWithTag("help_listen").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("help_listen").assertIsDisplayed()
    }

    @Test
    fun theButtonSaysTheExamplePlaysAndStopsIt() {
        var closed = false
        compose.setContent {
            PocketStudioTheme {
                var playing by remember { mutableStateOf(false) }
                CompositionLocalProvider(
                    LocalHelpListen provides { { playing = !playing } },
                    LocalHelpPlaying provides { playing },
                ) {
                    HelpDialog(Help("Kick", "La grosse caisse.")) { closed = true }
                }
            }
        }
        compose.onNodeWithTag("help_listen").assertTextEquals("▶ Écouter un exemple")
        compose.onNodeWithTag("help_listen").performClick()
        compose.onNodeWithTag("help_listen").assertTextEquals("■ Arrêter l'écoute")
        assert(!closed) { "the help closed when its example started" }
        compose.onNodeWithTag("help_listen").performClick()
        compose.onNodeWithTag("help_listen").assertTextEquals("▶ Écouter un exemple")
        compose.onNodeWithText("Compris").performClick()
        assert(closed)
    }
}
