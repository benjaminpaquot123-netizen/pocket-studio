package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the notes of a take are the ones played. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixNotesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.key(from: Double, to: Double) {
        recordPositionForTest = from
        synthNoteOn(60, 0.8f)
        recordPositionForTest = to
        synthNoteOff(60)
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

    @Test
    fun asPlayedBringsBackEveryNoteOfTheTake() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        vm.key(3.6, 4.0)
        vm.key(4.4, 5.0)
        vm.recordTake(TakeSource.KEYS)
        val played = vm.project.value.synthNotes.notes
        assertEquals("two notes played", 2, played.size)
        vm.takeInTime(1f)
        vm.takeAsPlayed()
        assertEquals("« Comme joué »: both back", played.map { it.start }, vm.project.value.synthNotes.notes.map { it.start })
    }

    @Test
    fun aKeyHeldLongerThanTheLoopIsNotWrittenShort() {
        val vm = vm()
        vm.recordTake(TakeSource.KEYS)
        val steps = vm.project.value.synthNotes.steps  // four bars once the take began
        vm.key(0.0, steps + 4.0)
        vm.recordTake(TakeSource.KEYS)
        val note = vm.project.value.synthNotes.notes.single()
        assertTrue("held ${steps + 4} sixteenths, written ${note.length / t.toDouble()}", note.length >= steps * t)
    }
}
