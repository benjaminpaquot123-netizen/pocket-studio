package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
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
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the voice tracks (takes, where they start, « Refaire un passage »). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauAudioTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun clip(file: String, take: Int, start: Int = 0, song: Boolean = false, seconds: Double = 8.0) =
        AudioClip(file, "Prise 12:00", seconds = seconds, take = take, start = start, song = song)

    private fun show(ui: () -> AudioTracksUi, actions: AudioTracksActions = AudioTracksActions()) {
        compose.setContent { PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui(), actions) } } }
        compose.waitForIdle()
    }

    private fun text(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = false).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    /** The take moved from bar 1 to bar 9: « Refaire » must offer bars of the take, not bars 1 to 4 where it no longer is. */
    @Test
    fun redoingAPassageFollowsAMovedTake() {
        val track = mutableStateOf(AudioTrack(0, "Voix", clip = clip("a.wav", 1, song = true)))
        val asked = mutableListOf<Pair<Int, Int>>()
        show({ AudioTracksUi(listOf(track.value), songBars = 16, songParts = listOf("A"), partStarts = listOf(0)) },
            AudioTracksActions(punch = { _, from, to -> asked += from to to }))
        compose.onNodeWithTag("audio_punch_0").performScrollTo()
        assertEquals("1", text("audio_punch_from_0"))
        compose.runOnIdle { track.value = AudioTrack(0, "Voix", clip = clip("a.wav", 1, start = 8 * 16, song = true)) }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the take plays bars 9 to 12, « Refaire » asked for bars $asked", asked.all { (from, to) -> from in 9..12 && to in 9..12 })
    }

    /** « Commence à la mesure »: a bar after the part's end makes the take silent everywhere; it must not be offered. */
    @Test
    fun noStartBarSilencesTheTake() {
        val p = Project(song = listOf(SongPart(0, repeats = 4)), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip("a.wav", 1, seconds = 2.0))))
        val project = mutableStateOf(p)
        show({ project.value.let { AudioTracksUi(it.audioTracks, stepsPerBar = it.stepsPerBar, tempoBpm = it.tempoBpm) } },
            AudioTracksActions(setStart = { id, bar ->
                val t = project.value.audioTracks.first { it.id == id }
                project.value = project.value.withAudioTrack(t.copy(clip = t.clip!!.copy(start = (bar - 1) * project.value.stepsPerBar)))
            }))
        assertTrue("the take is heard at first", project.value.audioSpans(0).any { it.isNotEmpty() })
        val bars = project.value.partSteps(project.value.song[0]) / project.value.stepsPerBar
        compose.onNodeWithText("8").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("a part of $bars bar(s), the take put on bar 8: heard nowhere, nothing said", project.value.audioSpans(0).any { it.isNotEmpty() })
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
    }

    /** The tempo followed from a clock (119.5): the warning must not say the same number twice. */
    @Test
    fun theTempoWarningNeverSaysTheSameTempoTwice() {
        val c = clip("a.wav", 1).copy(bpm = 120.0)
        show({ AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = c)), tempoBpm = 119.5) })
        val nodes = compose.onAllNodesWithTag("audio_tempo_0").fetchSemanticsNodes()
        assertFalse("no warning to read", nodes.isEmpty())
        val said = compose.onNode(hasText("Enregistrée à", substring = true)).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
        val numbers = Regex("([0-9]+(?:[.,][0-9]+)?) BPM").findAll(said).map { it.groupValues[1] }.toList()
        assertEquals("« $said »", numbers.size, numbers.distinct().size)
    }
}
