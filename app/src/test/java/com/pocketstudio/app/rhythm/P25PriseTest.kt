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
        key(vm, 4.0, 5.0, 67)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        val take = clip.notes.single { it.pitch == 60 }
        val other = clip.notes.single { it.pitch == 67 }
        vm.replaceNoteClip(clip.copy(notes = listOf(other)), null)
        val drawn = Note(8 * NoteClip.TICKS_PER_STEP, take.length, 60, 0.85f)
        vm.replaceNoteClip(clip.copy(notes = listOf(other, drawn)), null)
        assertNotNull("the take's card is still there", vm.noteTake.value)
        vm.redoTake()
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
        assertNotNull("the take's card is still there", vm.noteTake.value)
        vm.redoTake()
        assertEquals(emptyList<Note>(), vm.project.value.synthNotes.notes)
    }

    /** A note drawn, then moved away: a note of the take brought to the very place it left is still the take's. */
    @Test
    fun aTakesNoteBroughtWhereADrawnOneWasGoesWithTheTake() {
        val vm = fresh()
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        key(vm, 1.3, 2.0)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        val take = vm.project.value.synthNotes.notes.single()
        fun notes(vararg n: Note) = vm.replaceNoteClip(vm.project.value.synthNotes.copy(notes = n.toList()), null)
        val drawn = take.copy(start = take.start + 4 * NoteClip.TICKS_PER_STEP)
        val moved = drawn.copy(start = drawn.start + 4 * NoteClip.TICKS_PER_STEP)
        notes(take, drawn)
        notes(take, moved)
        notes(drawn, moved)
        assertNotNull("the take's card is still there", vm.noteTake.value)
        vm.redoTake()
        assertEquals(listOf(moved), vm.project.value.synthNotes.notes)
    }

    /** Hundreds of notes dragged together with the take's: « Refaire » takes the take's away, and leaves the others. */
    @Test
    fun theWholeClipDraggedKeepsTheTakeApart() {
        val vm = fresh()
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        key(vm, 1.3, 2.0)
        vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        val take = clip.notes.single()
        val mine = (0 until 3).map { take.copy(start = take.start + (it + 1) * NoteClip.TICKS_PER_STEP, pitch = 62 + it) }
        vm.replaceNoteClip(clip.copy(notes = listOf(take) + mine), null)
        repeat(3) { vm.replaceNoteClip(vm.project.value.synthNotes.let { c -> c.copy(notes = c.notes.map { it.copy(start = it.start + NoteClip.TICKS_PER_STEP, pitch = it.pitch + 1) }) }, null) }
        assertNotNull("the take's card is still there", vm.noteTake.value)
        vm.redoTake()
        assertEquals(mine.map { it.copy(start = it.start + 3 * NoteClip.TICKS_PER_STEP, pitch = it.pitch + 3) }, vm.project.value.synthNotes.notes)
    }
}
