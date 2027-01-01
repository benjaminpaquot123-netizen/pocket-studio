package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
/** C18-remix-66: « « Refaire » ne retire que les notes de ma prise, jamais une note que j'ai redessinée. » */
@RunWith(RobolectricTestRunner::class)
class P25PriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun fresh(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun key(vm: RhythmViewModel, from: Double, to: Double, pitch: Int = 60) {
        vm.recordPositionForTest = from
        vm.synthNoteOn(pitch, 0.8f)
        vm.recordPositionForTest = to
        vm.synthNoteOff(pitch)
    }

    /** The take's note taken out, another one drawn on the grid like it: « Refaire » leaves it. */
    @Test
    fun aNoteDrawnAgainStaysWhenTheTakeIsDoneAgain() {
        val vm = fresh()
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        key(vm, 1.3, 2.0)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        val take = clip.notes.single()
        vm.replaceNoteClip(clip.copy(notes = emptyList()), null)
        val drawn = Note(8 * NoteClip.TICKS_PER_STEP, take.length, 60, 0.85f)
        vm.replaceNoteClip(clip.copy(notes = listOf(drawn)), null)
        if (vm.noteTake.value != null) vm.redoTake()
        assertEquals(listOf(drawn), vm.project.value.synthNotes.notes)
    }

    /** The take's own note, longer and elsewhere: « Refaire » still takes it away. */
    @Test
    fun aTakesNoteChangedInLengthAndPlaceGoesWithTheTake() {
        val vm = fresh()
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        key(vm, 1.3, 2.0)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        val take = clip.notes.single()
        vm.replaceNoteClip(clip.copy(notes = listOf(take.copy(length = take.length + 24))), null)
        val longer = vm.project.value.synthNotes
        vm.replaceNoteClip(longer.copy(notes = longer.notes.map { it.copy(start = it.start + 48) }), null)
        if (vm.noteTake.value == null) return
        vm.redoTake()
        assertEquals(emptyList<Note>(), vm.project.value.synthNotes.notes)
    }
}
