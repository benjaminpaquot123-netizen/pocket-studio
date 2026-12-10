package com.pocketstudio.app.synth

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
 * ([ClearTrackTest]); an « Annuler » right beside it brings the notes back in one touch.
 */
@RunWith(RobolectricTestRunner::class)
class T12ClearTrackUndoTest {
    @get:Rule val compose = createComposeRule()

    private val clip = NoteClip(16, (0 until 8).map { Note(start = it * 48, length = 48, pitch = 60 + it, velocity = 1f) })

    @Test
    fun annulerBringsTheNotesBack() {
        val cleared = mutableListOf<Int>()
        val restored = mutableListOf<NoteClip>()
        val tracks = Project().instrumentTracks.map { it.copy(notes = clip) }
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    notes = NotesUi(clip, emptyList(), -1, PianoRollActions(replaceClip = { c, _ -> restored += c })),
                    tracks = TracksUi(tracks, selected = tracks.first().id, clear = { cleared += it }, scene = "B"),
                )
            }
        }
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
        compose.onNodeWithTag("track_clear_button").performClick()
        assertEquals(listOf(tracks.first().id), cleared)
        compose.onNodeWithTag("track_clear_undo").performClick()
        assertEquals(listOf(clip), restored)
        compose.onNodeWithTag("track_clear_undo").assertDoesNotExist()
    }
}
