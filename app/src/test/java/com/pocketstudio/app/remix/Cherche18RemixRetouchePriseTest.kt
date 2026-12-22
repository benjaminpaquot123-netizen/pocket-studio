package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.NoteEdits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the card of a take whose notes were edited in the piano roll. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixRetouchePriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Two keys recorded a little off the grid, then the whole take an octave up in the roll. */
    private fun takeAnOctaveUp(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vm.recordTake(TakeSource.KEYS)
        listOf(1.3 to 2.0, 5.3 to 6.0).forEach { (from, to) ->
            vm.recordPositionForTest = from
            vm.synthNoteOn(60, 0.8f)
            vm.recordPositionForTest = to
            vm.synthNoteOff(60)
        }
        vm.recordTake(TakeSource.KEYS)
        assertEquals("the card of the take is there", TakePhase.DONE, vm.noteTake.value?.phase)
        val clip = vm.project.value.synthNotes
        assertEquals(2, clip.notes.size)
        vm.replaceNoteClip(NoteEdits.transpose(clip, clip.notes.toSet(), 12).clip, null)
        assertEquals(listOf(72, 72), vm.project.value.synthNotes.notes.map { it.pitch })
        return vm
    }

    @Test
    fun recordAgainTakesAwayTheEditedTake() {
        val vm = takeAnOctaveUp()
        // The card gone with the edit would be as good: nothing then says « Refaire ».
        if (vm.noteTake.value?.phase != TakePhase.DONE) return
        vm.redoTake()
        assertEquals("« Refaire » records over the old take", 0, vm.project.value.synthNotes.notes.size)
    }

    @Test
    fun putInTimeMovesTheEditedTakeOrDoesNotSayIt() {
        val vm = takeAnOctaveUp()
        val before = vm.project.value.synthNotes.notes.map { it.start }
        assertTrue("$before", before.any { it % NoteClip.TICKS_PER_STEP != 0 })
        vm.takeInTime(1f)
        val said = vm.noteTake.value?.strength
        val after = vm.project.value.synthNotes.notes.map { it.start }
        assertTrue("the card says « en rythme » ($said), the notes did not move: $after", said == null || after.all { it % NoteClip.TICKS_PER_STEP == 0 })
    }
}
