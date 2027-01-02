package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot SESSION-SYNTH, P-g5: a Basse track opens in single notes, low (not « Accords » around Do4 from the track before). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SessionSynthBassRollTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aBassTrackOpensInSingleNotesLow() {
        var track by mutableStateOf("Accords")
        compose.setContent {
            PocketStudioTheme {
                PianoRoll(NoteClip(16, emptyList()), emptyList(), playStep = -1, actions = PianoRollActions(), gridHeight = 380.dp, trackName = track)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").performClick()
        compose.onNodeWithTag("chord_mode").assertIsSelected()
        // « + Basse »: the same roll now shows the new bass track.
        track = "Basse ronde"
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsNotSelected()
        compose.onNodeWithTag("roll_key_40", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun aBassOpenedFirstIsLowToo() {
        compose.setContent {
            PocketStudioTheme {
                PianoRoll(NoteClip(16, emptyList()), emptyList(), playStep = -1, actions = PianoRollActions(), gridHeight = 380.dp, trackName = "Basse")
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsNotSelected()
        compose.onNodeWithTag("roll_key_40", useUnmergedTree = true).assertIsDisplayed()
    }
}
