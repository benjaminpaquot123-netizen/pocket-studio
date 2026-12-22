package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Note
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot REP-RVM, SONS-31: « Poser ou allonger une note sur une autre de même hauteur ne laisse jamais deux notes qui se
 * chevauchent (la première est coupée). »
 */
@RunWith(RobolectricTestRunner::class)
class RepRvmNotesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    private fun RhythmViewModel.spans() = project.value.synthNotes.notes.map { Triple(it.start, it.end, it.pitch) }

    @Test
    fun aNotePlacedOnALongerOneCutsIt() {
        val vm = vm()
        vm.addNote(Note(0, 96, 60))
        vm.addNote(Note(48, 24, 60))
        vm.addNote(Note(24, 48, 64))
        assertEquals(listOf(Triple(0, 48, 60), Triple(24, 72, 64), Triple(48, 72, 60)), vm.spans())
    }

    @Test
    fun aLongNotePlacedBeforeAnotherStopsThere() {
        val vm = vm()
        vm.addNote(Note(48, 24, 60))
        vm.addNote(Note(24, 96, 60))
        assertEquals(listOf(Triple(24, 48, 60), Triple(48, 72, 60)), vm.spans())
    }

    @Test
    fun aNoteLengthenedOverTheNextStopsThere() {
        val vm = vm()
        val first = Note(0, 24, 60)
        vm.addNote(first)
        vm.addNote(Note(48, 24, 60))
        vm.changeNote(first, first.copy(length = 96))
        assertEquals(listOf(Triple(0, 48, 60), Triple(48, 72, 60)), vm.spans())
    }

    @Test
    fun aNoteMovedOntoAnotherCutsIt() {
        val vm = vm()
        val moved = Note(120, 24, 62)
        vm.addNote(Note(0, 96, 60))
        vm.addNote(moved)
        vm.changeNote(moved, moved.copy(start = 48, pitch = 60))
        assertEquals(listOf(Triple(0, 48, 60), Triple(48, 72, 60)), vm.spans())
    }

    @Test
    fun aChordOnHeldNotesLeavesNoOverlap() {
        val vm = vm()
        vm.addChord(0, 96, 60)
        vm.addChord(48, 96, 60)
        val notes = vm.project.value.synthNotes.notes
        for ((_, same) in notes.groupBy { it.pitch }) for ((a, b) in same.sortedBy { it.start }.zipWithNext()) assertEquals(b.start, a.end)
        assertEquals(6, notes.size)
    }

    @Test
    fun aStrengthAloneCutsNothing() {
        val vm = vm()
        val under = Note(0, 96, 60)
        // Two notes that already overlap (an old project, a MIDI file).
        vm.replaceNoteClip(vm.project.value.synthNotes.copy(notes = listOf(under, Note(48, 24, 60))), null)
        vm.changeNote(under, under.copy(velocity = 0.3f))
        assertEquals(listOf(Triple(0, 96, 60), Triple(48, 72, 60)), vm.spans())
    }
}
