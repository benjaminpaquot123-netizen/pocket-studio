package com.pocketstudio.app.rhythm

import com.pocketstudio.app.record.TakeSource
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-91B: takes, « Garder », Live cells and the notes tools. */
@RunWith(RobolectricTestRunner::class)
class C18t91bFullClipTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    /** A clip as full as it can be: a note added leaves the others, or says why it cannot. */
    @Test
    fun aNoteAddedToAFullClipDropsNoOther() {
        val full = (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) }
        val vm = vm { it.copy(synthNotes = NoteClip(256, full)) }
        assertEquals(512, vm.project.value.synthNotes.notes.size)
        vm.addNote(Note(0, 12, 72))
        assertEquals("the notes of before, all of them", full.toSet(), vm.project.value.synthNotes.notes.toSet())
        assertEquals(tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", 512), vm.notice.value)
    }

    private fun fullClip() = NoteClip(256, (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) })

    /** C18-rythme-39: « Accord » in a full clip: none of its notes goes, and it is said. */
    @Test
    fun aChordAddedToAFullClipDropsNoOther() {
        val vm = vm { it.copy(synthNotes = fullClip()) }
        val before = vm.project.value.synthNotes.notes.toSet()
        vm.addChord(0, 72, 12)
        val after = vm.project.value.synthNotes.notes.toSet()
        assertTrue("notes gone: ${(before - after).size}", after.containsAll(before))
        assertNotNull("nothing says why", vm.notice.value)
    }

    /** S06: « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. » */
    @Test
    fun aNotePlayedInAFullLoopDropsNoOther() {
        val vm = vm { it.copy(synthNotes = fullClip()) }
        val before = vm.project.value.synthNotes.notes.toSet()
        played(vm, 3.0, 6.0, 72)
        val after = vm.project.value.synthNotes.notes.toSet()
        assertEquals("notes gone", emptySet<Note>(), before - after)
        // T18-04 (« Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. »): said once the take is over.
        assertEquals(tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", 512), vm.notice.value)
    }

    /** The same key played again over its own note takes no room: it still replaces it. */
    @Test
    fun control_aNotePlayedOverItsOwnInAFullLoopReplacesIt() {
        val vm = vm { it.copy(synthNotes = fullClip()) }
        played(vm, 3.0, 6.0, 60)
        val notes = vm.project.value.synthNotes.notes
        assertEquals(512, notes.size)
        assertEquals("held three steps", 72, notes.single { it.pitch == 60 && it.start == 72 }.length)
    }

    private fun played(vm: RhythmViewModel, from: Double, to: Double, pitch: Int) {
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        vm.recordTake(TakeSource.KEYS)
        at(from); vm.synthNoteOn(pitch)
        at(to); vm.synthNoteOff(pitch)
        vm.recordTake(TakeSource.KEYS)
    }
}
