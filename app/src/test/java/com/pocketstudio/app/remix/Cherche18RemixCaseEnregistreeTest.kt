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

/** CHERCHE-18, zone remix: a Live cell being recorded, stopped by ■, and the sustain pedal. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixCaseEnregistreeTest {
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

    /** Two notes over two bars, the music running, heard from 20 to 48. */
    private fun recording(): RhythmViewModel = open().apply {
        at(20.0) { if (!transport.value.playing) togglePlay(); recordCell(SongPart.inst(0), 1) }
        at(32.0) { liveNoteOn(0, 60, 0.8f) }
        at(34.0) { liveNoteOff(0, 60) }
        at(40.0) { liveNoteOn(0, 64, 0.8f) }
        at(42.0) { liveNoteOff(0, 64) }
    }

    private fun RhythmViewModel.cell() = project.value.allScenes.getOrNull(1)?.synthNotes ?: NoteClip()

    @Test
    fun control_endingTheCellByItselfKeepsTheNotes() {
        val vm = recording()
        vm.at(48.0) { stopCellRecording() }
        assertEquals(listOf(60, 64), vm.cell().notes.map { it.pitch })
    }

    /** ■, then the cell touched to end it, the app having been open for a minute before ▶. */
    @Test
    fun stoppingTheMusicKeepsWhatTheCellRecorded() {
        val vm = recording()
        vm.at(48.0) { togglePlay() }
        // At rest the clock is the time since the app opened, not the music's (playedClock).
        vm.at(560.0) { stopCellRecording() }
        assertEquals("said: ${vm.notice.value}", listOf(60, 64), vm.cell().notes.map { it.pitch })
    }

    private fun pedalled(vm: RhythmViewModel) {
        vm.at(32.0) { midiControl(0, 64, 127); midiNote(0, 62, 0.8f, true) }
        vm.at(33.0) { midiNote(0, 62, 0f, false) }
        vm.at(40.0) { midiControl(0, 64, 0) }
    }

    @Test
    fun aNoteHeldByThePedalIsHeldInTheCell() {
        val vm = open()
        vm.at(20.0) { recordCell(SongPart.inst(0), 1) }
        pedalled(vm)
        vm.at(48.0) { stopCellRecording() }
        assertEquals(listOf(8 * t), vm.cell().notes.map { it.length })
    }

    @Test
    fun aNoteHeldByThePedalIsHeldInWhatIsKeptAfterwards() {
        val vm = open()
        pedalled(vm)
        vm.at(41.0) { keepPlayed() }
        val kept = vm.project.value.synthNotes.notes.filter { it.pitch == 62 }
        assertEquals("${vm.project.value.synthNotes.notes}", listOf(8 * t), kept.map { it.length })
    }
}
