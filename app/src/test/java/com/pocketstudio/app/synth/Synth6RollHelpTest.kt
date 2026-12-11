package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * SYNTH-6 (SONS-37): « Quand je vois En rythme, Legato, Humaniser ou Coller, une aide ou une étiquette me dit ce qu'ils
 * font. » « En rythme 50 % » has the help on putting notes back in time (« Coller mes. N » says it already).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp")
class Synth6RollHelpTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(4) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    @Test
    fun inTimeHasItsHelp() {
        compose.setContent {
            PocketStudioTheme { PianoRoll(NoteClip(steps = 64), emptyList(), -1, PianoRollActions(), harmony = Harmony()) }
        }
        idle()
        compose.onNodeWithTag("quantize_50").assertIsDisplayed()
        compose.onNodeWithTag("help_Quantifier", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }
}
