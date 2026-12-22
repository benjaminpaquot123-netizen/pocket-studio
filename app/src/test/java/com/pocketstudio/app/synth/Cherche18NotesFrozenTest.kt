package com.pocketstudio.app.synth

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « notes »: a frozen track's notes wait for « Dégeler », from the track's menu too. */
@RunWith(RobolectricTestRunner::class)
class Cherche18NotesFrozenTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private fun frozen(): RhythmViewModel {
        var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 48, 40), Note(48, 48, 43)))) })
        p = Freeze.frozen(p, 1, "frozen-c18.wav", 2.0, "Basse gelée")!!.sanitized()
        val id = "frozen-c18-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        assertTrue("witness: the track is frozen", Freeze.isFrozen(vm.project.value, 1))
        assertEquals("witness: its notes are there", 2, vm.project.value.track(1).notes.notes.size)
        return vm
    }

    /** Witness: « Effacer » in the notes page of the frozen track says « Dégeler » and keeps the notes. */
    @Test
    fun witnessTheNotesPageKeepsAFrozenTracksNotes() {
        val vm = frozen()
        vm.selectTrack(1)
        vm.clearNotes()
        assertEquals(2, vm.project.value.track(1).notes.notes.size)
        assertNotNull(vm.notice.value)
    }

    /** « Vider dans la partie A », in the menu of the same frozen track: the same. */
    @Test
    fun theTracksMenuKeepsAFrozenTracksNotes() {
        val vm = frozen()
        vm.clearTrackNotes(1)
        assertEquals("the frozen track's notes are gone (still heard, frozen)", 2, vm.project.value.track(1).notes.notes.size)
    }
}
