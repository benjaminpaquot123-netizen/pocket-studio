package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * T12-32 (seat Ba): « Vider une piste me demande confirmation ou se défait d'un geste. » « Vider » still empties at once
 * ([ClearTrackTest]); an « Annuler » right beside it brings the notes back in one touch, and only while nothing new
 * was put there (never over new notes, never into another scene).
 */
@RunWith(RobolectricTestRunner::class)
class T12ClearTrackUndoTest {
    @get:Rule val compose = createComposeRule()

    private val clip = NoteClip(16, (0 until 8).map { Note(start = it * 48, length = 48, pitch = 60 + it, velocity = 1f) })
    private val tracks = Project().instrumentTracks.map { it.copy(notes = clip) }

    private var shown by mutableStateOf(clip)
    private var scene by mutableStateOf("B")
    private val cleared = mutableListOf<Int>()
    private val restored = mutableListOf<NoteClip>()

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    notes = NotesUi(shown, emptyList(), -1, PianoRollActions(replaceClip = { c, _ -> restored += c; shown = c })),
                    tracks = TracksUi(tracks, selected = tracks.first().id, clear = { cleared += it; shown = NoteClip(16) }, scene = scene),
                )
            }
        }
    }

    @Test
    fun annulerBringsTheNotesBack() {
        show()
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
        compose.onNodeWithTag("track_clear_button").performClick()
        assertEquals(listOf(tracks.first().id), cleared)
        compose.onNodeWithTag("track_clear_undo").performClick()
        assertEquals(listOf(clip), restored)
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
    }

    @Test
    fun newNotesTakeAnnulerAway() {
        show()
        compose.onNodeWithTag("track_clear_button").performClick()
        compose.onNodeWithTag("track_clear_undo").assertExists()
        shown = NoteClip(16, listOf(Note(start = 0, length = 24, pitch = 64, velocity = 1f)))
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
    }

    @Test
    fun anotherSceneHasNoAnnuler() {
        show()
        compose.onNodeWithTag("track_clear_button").performClick()
        scene = "A"
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
    }

    @Test
    fun annulerGoesAfterAWhile() {
        show()
        compose.onNodeWithTag("track_clear_button").performClick()
        compose.onNodeWithTag("track_clear_undo").assertExists()
        compose.mainClock.autoAdvance = false
        repeat(((UNDO_CLEAR_MS + 1_000) / 500).toInt()) { compose.mainClock.advanceTimeBy(500) }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
    }
}
