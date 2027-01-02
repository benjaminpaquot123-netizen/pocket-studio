package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F17, SONS-38: on the keyboard, the « Gamme » layout says which key it plays and lets the
 * user set it there (A Dorian): the keys then are the key's notes, the same harmony the chords use.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class F17ScaleKeyTest {
    @get:Rule val compose = createComposeRule()

    private var harmony by mutableStateOf(Harmony())

    @Test
    fun theScaleKeyboardSetsTheKeyItPlays() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    notes = NotesUi(NoteClip(16), emptyList(), -1, PianoRollActions(setHarmony = { harmony = it }), harmony = harmony),
                )
            }
        }
        compose.onNodeWithTag("key_layout_Scale").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("key_root_9").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("key_scale_Dorian").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(Harmony(9, Scale.Dorian), harmony.copy(lock = Harmony().lock))
        // La dorien from La 4: Fa♯ (78) is a key, Fa (77) is not.
        compose.onNodeWithTag("key_78", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("key_77", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("key_scale_Dorian").performScrollTo()
        compose.onRoot().captureRoboImage("screenshots/f17_clavier_gamme.png")
    }
}
