package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23SustainTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    @Test
    fun theSustainOfTheScreenHoldsTheTakesNotesLikeThePedal() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.recordPositionForTest = 1.0
        vm.synthNoteOn(60, 0.8f)
        vm.setSustain(true)
        vm.recordPositionForTest = 2.0
        vm.synthNoteOff(60)
        vm.recordPositionForTest = 6.0
        vm.setSustain(false)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(Note(t, 5 * t, 60, 0.8f)), vm.project.value.synthNotes.notes)
    }

    /** « Sustain » on since before the take: the note let go is written held to the end of the take. */
    @Test
    fun sustainOnBeforeTheTakeHoldsItsNotes() {
        val vm = vm()
        vm.setSustain(true)
        vm.recordTake(TakeSource.KEYS)
        vm.recordPositionForTest = 1.0
        vm.synthNoteOn(60, 0.8f)
        vm.recordPositionForTest = 2.0
        vm.synthNoteOff(60)
        vm.recordPositionForTest = 6.0
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(Note(t, 5 * t, 60, 0.8f)), vm.project.value.synthNotes.notes)
    }
}
