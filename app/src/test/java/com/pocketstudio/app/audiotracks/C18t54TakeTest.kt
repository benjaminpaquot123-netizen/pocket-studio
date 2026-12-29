package com.pocketstudio.app.audiotracks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The take just kept: listened to without scrolling (V1-101), and how to set it back on the beat (V1-121). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t54TakeTest {
    @get:Rule val compose = createComposeRule()

    private fun clip(take: Int, seconds: Double) = AudioClip("a.wav", "Prise 12:00", seconds = seconds, take = take)

    private fun show(ui: () -> AudioTracksUi, actions: AudioTracksActions) = compose.setContent {
        PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui(), actions) } }
    }

    /** The take just kept: the page as it is once « Arrêter et garder » is touched. */
    private fun keep(actions: AudioTracksActions) {
        val parts = List(3) { "Partie ${it + 1}" }
        fun page(clip: AudioClip?, recording: AudioRecordingUi?) =
            AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip)), songParts = parts, recording = recording)
        val ui = mutableStateOf(page(null, AudioRecordingUi(0, waiting = false, seconds = 3f, level = 0.5f)))
        show({ ui.value }, actions)
        compose.waitForIdle()
        ui.value = page(clip(1, 8.0), null)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        compose.onNodeWithTag("audio_kept_0").assertIsDisplayed()
    }

    @Test
    fun theTakeJustKeptIsListenedToWithoutScrolling() {
        val asked = ArrayList<Int>()
        keep(AudioTracksActions(playFrom = { asked += it }))
        assertEquals(1, compose.onAllNodesWithTag("audio_play_from_0").fetchSemanticsNodes().size)
        compose.onNodeWithTag("audio_play_from_0").assertIsDisplayed()
        compose.onNodeWithTag("audio_play_from_0").performClick()
        assertEquals(listOf(0), asked)
    }

    @Test
    fun theTakeJustKeptSaysHowToSetItBackOnTheBeat() {
        keep(AudioTracksActions())
        compose.onNodeWithTag("audio_kept_retime_0").assertIsDisplayed()
        compose.onNodeWithTag("audio_kept_retime_0").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1500)
        compose.waitForIdle()
        compose.onNodeWithTag("audio_earlier_0").assertIsDisplayed()
    }
}
