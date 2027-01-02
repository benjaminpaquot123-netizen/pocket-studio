package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** P-47, S-80-2: two keys of the controller that give the same note: each is written for as long as it was held. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P47DeuxTouchesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(): RhythmViewModel {
        val notes = NoteClip(notes = listOf(Note(0, 24, 60)))
        val p = Project(
            name = "Cases",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), synthNotes = notes), Scene("B")),
            scene = 0, drums = DrumPattern().toggle(0, 0), synthNotes = notes,
        ).sanitized()
        val id = "cells-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private fun RhythmViewModel.at(clock: Double, what: RhythmViewModel.() -> Unit) { playedClockForTest = clock; what() }

    private fun RhythmViewModel.cell() = project.value.allScenes.getOrNull(1)?.synthNotes ?: NoteClip()

    /** The first key from 32 to 36, the second from 34 to 40. */
    private fun RhythmViewModel.twoKeys() {
        at(32.0) { liveNoteOn(0, 60, 0.8f) }
        at(34.0) { liveNoteOn(0, 60, 0.8f) }
        at(36.0) { liveNoteOff(0, 60) }
        at(40.0) { liveNoteOff(0, 60) }
    }

    /** Each note whole, up to where the next of the same pitch starts: two steps, then six. */
    private val each = listOf(2 * t, 6 * t)

    @Test
    fun inACellBeingRecordedEachKeyIsWritten() {
        val vm = open()
        vm.at(20.0) { if (!transport.value.playing) togglePlay(); recordCell(SongPart.inst(0), 1) }
        vm.twoKeys()
        vm.at(48.0) { stopCellRecording() }
        assertEquals(each, vm.cell().notes.sortedBy { it.start }.map { it.length })
    }

    /** The same two keys on a MIDI keyboard. */
    @Test
    fun inACellBeingRecordedTwoMidiKeysAreWritten() {
        val vm = open()
        vm.at(20.0) { if (!transport.value.playing) togglePlay(); recordCell(SongPart.inst(0), 1) }
        vm.at(32.0) { midiNote(0, 60, 0.8f, true) }
        vm.at(34.0) { midiNote(0, 60, 0.8f, true) }
        vm.at(36.0) { midiNote(0, 60, 0f, false) }
        vm.at(40.0) { midiNote(0, 60, 0f, false) }
        vm.at(48.0) { stopCellRecording() }
        assertEquals(each, vm.cell().notes.sortedBy { it.start }.map { it.length })
    }

    /** Both let go under the pedal: both end with it, and the note played next is as long as it was held. */
    @Test
    fun underThePedalBothKeysEndWithIt() {
        val vm = open()
        vm.at(31.0) { recordSustain(true) }
        vm.twoKeys()
        vm.at(42.0) { recordSustain(false) }
        vm.at(44.0) { liveNoteOn(0, 60, 0.8f) }
        vm.at(45.0) { liveNoteOff(0, 60) }
        vm.at(47.0) { keepPlayed() }
        assertEquals(listOf(2 * t, 8 * t, t), vm.project.value.synthNotes.notes.sortedBy { it.start }.map { it.length })
    }

    @Test
    fun inWhatIsKeptAfterwardsEachKeyIsWritten() {
        val vm = open()
        vm.twoKeys()
        vm.at(41.0) { keepPlayed() }
        assertEquals(each, vm.project.value.synthNotes.notes.sortedBy { it.start }.map { it.length })
    }
}
