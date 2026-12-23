package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the voice tracks (takes, where they start, « Refaire un passage »). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t02PisteAudioTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun clip(file: String, take: Int, start: Int = 0, song: Boolean = false, seconds: Double = 8.0) =
        AudioClip(file, "Prise 12:00", seconds = seconds, take = take, start = start, song = song)

    private fun show(ui: () -> AudioTracksUi, actions: AudioTracksActions = AudioTracksActions()) {
        compose.setContent { PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui(), actions) } } }
        compose.waitForIdle()
    }

    /** « Vider la piste » with several takes: the others are still kept, they must stay in reach. */
    @Test
    fun theOtherTakesStayInReachOfAnEmptiedTrack() {
        val track = mutableStateOf(AudioTrack(0, "Voix", clip = clip("b.wav", 2), previous = clip("a.wav", 1)))
        // What the app's « Vider la piste » does (RhythmViewModel.clearAudioClip).
        show({ AudioTracksUi(listOf(track.value)) }, AudioTracksActions(clear = { track.value = track.value.copy(clip = null) }))
        compose.onNodeWithTag("audio_takes_0").assertExists()
        compose.onNodeWithContentDescription("Options de Voix").performClick()
        compose.onNodeWithText("Vider la piste").performClick()
        compose.waitForIdle()
        assertEquals("the other take is still kept", 1, track.value.otherTakes.size)
        assertTrue("nothing on screen shows the take still kept", compose.onAllNodesWithTag("audio_take_0_1").fetchSemanticsNodes().isNotEmpty())
    }

    /** A 25 s take is running: « Annuler » asks before throwing it away, so must « Supprimer la piste (Annuler possible) ». */
    @Test
    fun removingTheTrackWhileItRecordsAsksFirst() {
        var removed = 0
        show({ AudioTracksUi(listOf(AudioTrack(0, "Voix")), recording = com.pocketstudio.app.rhythm.AudioRecordingUi(0, waiting = false, seconds = 25f)) }, AudioTracksActions(remove = { removed++ }))
        compose.onNodeWithTag("audio_cancel").performScrollTo().performClick()
        compose.onNodeWithText("Jeter cette prise ?").assertExists()
        compose.onNodeWithText("Continuer la prise").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Options de Voix").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer la piste (Annuler possible)").performClick()
        compose.waitForIdle()
        assertEquals("the take running was thrown away without a question", 0, removed)
        compose.onNodeWithText("Continuer la prise").performClick()
        compose.waitForIdle()
        assertEquals("« Continuer la prise » keeps the track", 0, removed)
        compose.onNodeWithContentDescription("Options de Voix").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer la piste (Annuler possible)").performClick()
        compose.onNodeWithText("Jeter la prise").performClick()
        compose.waitForIdle()
        assertEquals("« Jeter la prise » removes it", 1, removed)
    }

    /** The question goes with the take it was about: one that ended by itself leaves nothing for the next recording. */
    @Test
    fun theQuestionDoesNotComeBackOnTheNextTake() {
        val running = AudioTracksUi(listOf(AudioTrack(0, "Voix")), recording = com.pocketstudio.app.rhythm.AudioRecordingUi(0, waiting = false, seconds = 25f))
        val ui = mutableStateOf(running)
        show({ ui.value })
        compose.onNodeWithContentDescription("Options de Voix").performScrollTo().performClick()
        compose.onNodeWithText("Supprimer la piste (Annuler possible)").performClick()
        compose.onNodeWithText("Jeter cette prise ?").assertExists()
        ui.value = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip("a.wav", 1))))
        compose.waitForIdle()
        ui.value = running
        compose.waitForIdle()
        compose.onNodeWithText("Jeter cette prise ?").assertDoesNotExist()
    }

    /**
     * V1-032: « Arrêter et garder » on a small screen: the take kept is in sight (the « Enregistrer sur » card comes back
     * above the tracks and pushed it under the fold).
     */
    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun theTakeKeptIsInSight() {
        val recording = AudioTracksUi(listOf(AudioTrack(0, "Voix")), recording = com.pocketstudio.app.rhythm.AudioRecordingUi(0, waiting = false, seconds = 8f))
        val ui = mutableStateOf(recording)
        compose.setContent { PocketStudioTheme { Box(Modifier.size(360.dp, 460.dp)) { AudioTracksScreen(ui.value, AudioTracksActions(stop = { ui.value = AudioTracksUi(listOf(AudioTrack(0, "Voix")), saving = true) })) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_stop").performScrollTo().performClick()
        compose.waitForIdle()
        // Written: on its track, as RhythmViewModel does.
        ui.value = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip("a.wav", 1))))
        compose.waitForIdle()
        compose.onNodeWithText("Ta prise est gardée sur la piste « Voix ».").assertIsDisplayed()
        compose.onNodeWithText("Prise 1 · 8,0 s").assertIsDisplayed()
    }
}
