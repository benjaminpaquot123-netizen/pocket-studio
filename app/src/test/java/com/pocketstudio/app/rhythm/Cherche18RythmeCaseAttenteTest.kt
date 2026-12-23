package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone « rythme »: what was played is lost by waiting (a Live cell) or by the other machine's Start. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RythmeCaseAttenteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val screens = com.pocketstudio.app.TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(): RhythmViewModel {
        val drums = DrumPattern().toggle(0, 0)
        val p = Project(name = "Cases", scenes = listOf(Scene("A", drums), Scene("B")), scene = 0, drums = drums).sanitized()
        val id = "wait-" + System.nanoTime()
        store.save(id, p)
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private fun RhythmViewModel.at(clock: Double, what: RhythmViewModel.() -> Unit) { playedClockForTest = clock; what() }

    /** Two notes over the first bar of a melodic cell, « ■ Fin » [bars] bars after its start. */
    private fun cellEndedAfter(bars: Int): RhythmViewModel = open().apply {
        at(16.0) { if (!transport.value.playing) togglePlay(); recordCell(SongPart.inst(0), 1) }
        at(16.0) { liveNoteOn(0, 60, 0.8f) }
        at(18.0) { liveNoteOff(0, 60) }
        at(24.0) { liveNoteOn(0, 64, 0.8f) }
        at(26.0) { liveNoteOff(0, 64) }
        at(16.0 + bars * 16) { stopCellRecording() }
    }

    private fun RhythmViewModel.cell() = project.value.allScenes.getOrNull(1)?.synthNotes ?: NoteClip()

    @Test
    fun control_aCellEndedAtOnceKeepsItsNotes() {
        assertEquals(listOf(60, 64), cellEndedAfter(2).cell().notes.map { it.pitch })
    }

    @Test
    fun aCellEndedLongAfterTheLastNoteKeepsItsNotes() {
        val vm = cellEndedAfter(20)
        assertEquals("said: ${vm.notice.value}", listOf(60, 64), vm.cell().notes.map { it.pitch })
    }

    private fun recordingKeys(): RhythmViewModel = open().apply {
        playingForTest = true
        recordTake(TakeSource.KEYS)
        assertTrue("the take never started", recording.value && transport.value.playing)
    }

    private fun RhythmViewModel.playOneNote() {
        recordPositionForTest = 1.0; synthNoteOn(60, 0.8f)
        recordPositionForTest = 2.0; synthNoteOff(60)
        recordTake(TakeSource.KEYS)
    }

    @Test
    fun control_aTakeOnItsOwnWritesTheNote() {
        val vm = recordingKeys()
        vm.playOneNote()
        assertEquals(listOf(60), vm.project.value.synthNotes.notes.map { it.pitch })
    }

    @Test
    fun aStartFromTheOtherMachineKeepsTheTakeGoing() {
        val vm = recordingKeys()
        vm.midiStart(fromTop = true)
        assertTrue("the music plays again from the top", vm.transport.value.playing)
        assertTrue("the music plays, the take ended without a word (said: ${vm.notice.value})", vm.recording.value)
    }
}
