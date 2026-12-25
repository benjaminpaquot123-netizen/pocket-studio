package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import com.pocketstudio.model.NoteNames
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** SEA-19: the octave the selector shows is the one the keys say (« Octave 3 » plays « Do 3 », not « Do 4 »). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class SeaROctaveKeysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theKeysSayTheOctaveTheSelectorShows() {
        // The selector of octave 4 (MIDI 60 upward) reads « Octave 3 » in Do Ré Mi.
        val shown = NoteNames.keyboardOctave(4, false)
        compose.setContent { PocketStudioTheme { Keyboard(60, 1, { _, _ -> }, {}) } }
        assertEquals(1, compose.onAllNodesWithContentDescription("Do $shown").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithContentDescription("Do ${shown + 1}").fetchSemanticsNodes().size)
    }
}
