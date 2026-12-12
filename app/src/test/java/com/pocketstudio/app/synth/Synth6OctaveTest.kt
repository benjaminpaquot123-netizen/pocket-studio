package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteNames
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot SYNTH-6, SONS-28: the octave label matches the keys shown. The « gamme » keys named their octave the English
 * way (« Do 4 ») under a selector reading « Octave 3 » in Do Ré Mi.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class Synth6OctaveTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theScaleKeysSayTheOctaveTheSelectorShows() {
        val shown = NoteNames.keyboardOctave(4, false)
        compose.setContent {
            PocketStudioTheme { PlayKeys(KeyLayout.Scale, 4, 2, Harmony(), false, { _, _ -> }, {}, 200.dp) }
        }
        assertEquals(1, compose.onAllNodesWithContentDescription("Do $shown").fetchSemanticsNodes().size)
        // The scale runs root to root: the top Do is one octave up, never two.
        assertEquals(1, compose.onAllNodesWithContentDescription("Do ${shown + 1}").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithContentDescription("Do ${shown + 2}").fetchSemanticsNodes().size)
    }
}
