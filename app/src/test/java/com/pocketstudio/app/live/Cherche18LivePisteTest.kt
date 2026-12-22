package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone live: the track chips of Live › Notes while a cell records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LivePisteTest {
    @get:Rule
    val compose = createComposeRule()

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun stopped() {
        vmUnderTest?.stop()
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** A: a kick and two synth notes; B: a 303 line only (its drum and synth cells empty). */
    private fun open(): RhythmViewModel {
        val notes = NoteClip(notes = listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) })
        val p = Project(
            name = "Cases",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), synthNotes = notes), Scene("B", acid = acid)),
            scene = 0, drums = DrumPattern().toggle(0, 0), synthNotes = notes,
        ).sanitized()
        val id = "cells-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return RhythmViewModel(app).also { vmUnderTest = it }
    }

    private val toCell = "Tes notes vont dans la case"

    /** The cell of the first synth track records; [change]: the other track's chip touched before playing. */
    private fun playedInto(change: Boolean): RhythmViewModel {
        val vm = open()
        while (vm.project.value.instrumentTracks.size < 2) vm.addTrack()
        val other = vm.project.value.instrumentTracks.first { it.id != 0 }.id
        compose.setContent {
            val p by vm.project.collectAsState()
            val rec by vm.cellRecording.collectAsState()
            PocketStudioTheme { LiveScreen(LiveScreenUi(p, cellRecording = rec), liveActionsOf(vm, cellLibrary = { _, _ -> })) }
        }
        vm.playedClockForTest = 20.0
        compose.onNodeWithTag("live_pad_${SongPart.inst(0)}_1").performClick()
        compose.onNodeWithTag("live_cell_record").performClick()
        compose.waitForIdle()
        assertEquals(CellRecording(SongPart.inst(0), 1), vm.cellRecording.value)
        if (change) compose.onNodeWithTag("live_notes_track_$other").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        vm.playedClockForTest = 32.0
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center) }
        compose.waitForIdle()
        vm.playedClockForTest = 34.0
        compose.onNodeWithTag("live_note_60").performTouchInput { up() }
        compose.waitForIdle()
        return vm
    }

    private fun stopped(vm: RhythmViewModel): Boolean {
        vm.playedClockForTest = 48.0
        vm.stopCellRecording()
        compose.waitForIdle()
        assertNull(vm.cellRecording.value)
        return vm.project.value.cellHasContent(SongPart.inst(0), 1)
    }

    /** The reference: the cell's own track. */
    @Test
    fun notesPlayedOnTheCellsTrackGoIntoTheCell() {
        assertTrue(stopped(playedInto(change = false)))
    }

    /** Any way out will do: the notes in the cell, or no word that they go there. */
    @Test
    fun notesSaidToGoIntoTheCellAreInIt() {
        val vm = playedInto(change = true)
        val said = compose.onAllNodesWithText(toCell, substring = true).fetchSemanticsNodes().isNotEmpty()
        val kept = stopped(vm)
        assertTrue("« $toCell » and the cell stays empty (« ${vm.notice.value} »)", kept || !said)
    }

    /** An audio cell records the microphone: the keys do not go into it. */
    @Test
    fun theKeysAreNotSaidToGoIntoAnAudioCell() {
        val vm = open()
        vm.addAudioTrack()
        val key = SongPart.audio(vm.project.value.audioTracks.first().id)
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(vm.project.value, cellRecording = CellRecording(key, 1)), LiveActions(), initialTab = LivePanelTab.Notes)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("live_note_60").assertExists()
        assertEquals(0, compose.onAllNodesWithText(toCell, substring = true).fetchSemanticsNodes().size)
    }
}
