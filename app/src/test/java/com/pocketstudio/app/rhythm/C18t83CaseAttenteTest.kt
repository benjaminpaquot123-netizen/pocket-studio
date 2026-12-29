package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18-rythme-395: the other machine's Start puts the music back at the top, the notes take goes on. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t83CaseAttenteTest {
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
        assertTrue("the music plays, the take ended (said: ${vm.notice.value})", vm.recording.value)
    }
}
