package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** P-14, V2-334: « J'ajoute une piste vide : un message le dit et la page s'ouvre en haut. » (the page; the message: P14TrackUndoTest). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class P14SynthTopTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var tracks by mutableStateOf(listOf(InstrumentTrack(0, "Basse"), InstrumentTrack(1, "Refrain")))
    private var selected by mutableStateOf(0)

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }

    /** How far down the page is: the tallest thing that scrolls up and down. */
    private fun down(): Float = page().config[SemanticsProperties.VerticalScrollAxisRange].value()

    private fun page() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange), useUnmergedTree = true)
        .fetchSemanticsNodes().maxBy { it.size.height }

    private fun show(notes: Boolean) {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(), startWithNotes = notes,
                        notes = NotesUi(NoteClip(16, listOf(Note(0, 24, 48, 0.8f))), emptyList(), -1, PianoRollActions(setHarmony = {}), Harmony()),
                        browser = SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = SoundLibrary.SYNTH[1].name),
                        tracks = TracksUi(tracks, selected),
                    )
                }
            }
        }
        idle()
        compose.onNode(SemanticsMatcher("the page") { it.id == page().id }, useUnmergedTree = true).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 900f) }
        idle()
        assertTrue("the page never went down", down() > 0f)
    }

    private fun addedTrackOpensAtTheTop(notes: Boolean) {
        show(notes)
        compose.runOnIdle { tracks = tracks + InstrumentTrack(2, "Piste 3"); selected = 2 }
        idle()
        assertEquals("the page of the track just added", 0f, down(), 0.5f)
    }

    @Test
    fun aTrackAddedOpensItsKeyboardPageAtTheTop() = addedTrackOpensAtTheTop(notes = false)

    @Test
    fun aTrackAddedOpensItsNotesPageAtTheTop() = addedTrackOpensAtTheTop(notes = true)

    /** Control: another track chosen, or this one renamed, leaves the page where the hand put it. */
    @Test
    fun aTrackChosenLeavesThePageInPlace() {
        show(notes = false)
        val at = down()
        compose.runOnIdle { selected = 1 }
        idle()
        compose.runOnIdle { tracks = tracks.map { if (it.id == 1) it.copy(name = "Pont") else it } }
        idle()
        assertEquals(at, down(), 1f)
    }
}
