package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.Help
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DIALOG-09 (GUIDE-1): « Quand je touche « ▶ Écouter un exemple » dans une aide, l'exemple joue tout de suite et le
 * bouton montre qu'il joue. » An example that cannot start (no audio here) says so instead of its ▶ going quiet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Guide1ExampleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aGlossaryExampleThatCannotPlaySaysSo() {
        compose.setContent {
            PocketStudioTheme {
                LearnLayer { HelpDot(Help("Kick", "La grosse caisse.")) }
            }
        }
        compose.onNodeWithTag("help_Kick").performClick()
        compose.onNodeWithTag("help_listen").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("learn_play_failed").assertIsDisplayed()
    }
}
