package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

/**
 * T12-73 (seat Dc): « Le mode Accords garde le même état d'une piste à l'autre. » A bass track still opens in single
 * notes (P-g5, [SessionSynthBassRollTest]), but leaving it gives the other tracks back the user's own « Accords ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T12ChordModeAcrossTracksTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(track: () -> String) = compose.setContent {
        PocketStudioTheme {
            PianoRoll(NoteClip(16, emptyList()), emptyList(), playStep = -1, actions = PianoRollActions(), gridHeight = 380.dp, trackName = track())
        }
    }

    @Test
    fun chordsComeBackAfterTheBass() {
        var track by mutableStateOf("Accords")
        show { track }
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").performClick()
        compose.onNodeWithTag("chord_mode").assertIsSelected()
        track = "Basse ronde"
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsNotSelected()
        track = "Mélodie"
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsSelected()
        track = "Accords"
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsSelected()
    }

    @Test
    fun offStaysOffFromTrackToTrack() {
        var track by mutableStateOf("Accords")
        show { track }
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsNotSelected()
        track = "Basse ronde"
        compose.waitForIdle()
        track = "Mélodie"
        compose.waitForIdle()
        compose.onNodeWithTag("chord_mode").assertIsNotSelected()
    }
}
