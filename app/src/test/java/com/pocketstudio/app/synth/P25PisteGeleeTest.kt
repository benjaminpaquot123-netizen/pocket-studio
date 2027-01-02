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
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** N-35-1: « Je choisis une piste gelée pendant une prise : la fenêtre « Piste gelée » s'affiche une fois, pas à chaque touche relâchée. » */
@RunWith(RobolectricTestRunner::class)
class P25PisteGeleeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private fun open(): RhythmViewModel {
        var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 48, 40)))) })
        p = Freeze.frozen(p, 1, "frozen-take-p25.wav", 2.0, "Basse gelée")!!
        val id = "take-p25-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        assertTrue("witness: frozen", Freeze.isFrozen(vm.project.value, 1))
        return vm
    }

    private val said get() = tr("Piste gelée : « Dégeler » pour modifier ses notes.")

    private fun key(vm: RhythmViewModel, from: Double) {
        vm.recordPositionForTest = from
        vm.recordNoteOn(60, 0.8f)
        vm.recordPositionForTest = from + 1.0
        vm.recordNoteOff(60)
    }

    /** ● on the track that is not frozen, then the frozen one chosen: said at the first key only, and again in the next take. */
    @Test
    fun theFrozenTrackIsSaidOnceInATake() {
        val vm = open()
        vm.selectTrack(0)
        vm.toggleRecord(notes = true)
        vm.selectTrack(1)
        vm.dismissNotice()
        key(vm, 2.0)
        assertEquals("the first key", said, vm.notice.value)
        vm.dismissNotice()
        key(vm, 4.0)
        assertNull("the second key", vm.notice.value)
        vm.toggleRecord()
        vm.selectTrack(0)
        vm.toggleRecord(notes = true)
        vm.selectTrack(1)
        vm.dismissNotice()
        key(vm, 2.0)
        assertEquals("the next take", said, vm.notice.value)
        vm.toggleRecord()
    }
}
