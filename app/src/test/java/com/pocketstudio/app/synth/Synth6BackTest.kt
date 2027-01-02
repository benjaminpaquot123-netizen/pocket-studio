package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * SYNTH-6 (SONS-32): « Quand je touche Retour dans le synthé (éditeur de son ou Notes), je reviens d'un cran à la vue
 * de la piste, puis à l'écran d'avant, sans quitter le projet d'un coup. » Down in the sound's settings, Back takes
 * the page up to the track's keys first (it left the screen at once). The Notes view's step is Tour 10's F131.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h700dp")
class Synth6BackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    @Test
    fun backFromTheSoundGoesUpToTheKeysFirst() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    browser = com.pocketstudio.app.sounds.SoundBrowserUi(
                        com.pocketstudio.model.SoundCategories.SYNTH, com.pocketstudio.model.SoundLibrary.SYNTH, emptyList(),
                        current = com.pocketstudio.model.SoundLibrary.SYNTH[1].name,
                    ),
                )
            }
        }
        idle()
        repeat(2) { compose.onNodeWithTag("sounds_save").performScrollTo(); idle() }
        // The sound browser's own Back (up a folder) comes first; then the page goes up to the keys, never out.
        var backs = 0
        while (backs < 4 && runCatching { compose.onNodeWithTag("keyboard").assertIsDisplayed() }.isFailure) {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            idle()
            backs++
            assertFalse("Back left the screen at once", compose.activity.isFinishing)
        }
        compose.onNodeWithTag("keyboard").assertIsDisplayed()
    }
}
