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

/** CHERCHE-18, zone « rythme »: « Sustain » of the keyboard, lit during a ● take, holds the notes heard; the take writes them short. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSustainTest {
    private val t = NoteClip.TICKS_PER_STEP

    /** A key held for one step, [hold] lit until the sixth step: the notes written. */
    private fun take(litBefore: Boolean = false, hold: RhythmViewModel.(Boolean) -> Unit): List<Note> {
        val app = ApplicationProvider.getApplicationContext<Application>()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        if (litBefore) vm.hold(true)
        vm.recordTake(TakeSource.KEYS)
        vm.recordPositionForTest = 1.0
        vm.synthNoteOn(60, 0.8f)
        if (!litBefore) vm.hold(true)
        vm.recordPositionForTest = 2.0
        vm.synthNoteOff(60)
        vm.recordPositionForTest = 6.0
        vm.hold(false)
        vm.recordTake(TakeSource.KEYS)
        return vm.project.value.synthNotes.notes
    }

    @Test
    fun theSustainButtonHoldsTheNoteWritten() {
        assertEquals(listOf(Note(t, 5 * t, 60, 0.8f)), take { setSustain(it) })
    }

    @Test
    fun theSustainButtonLitBeforeTheTakeHoldsTheNoteWritten() {
        assertEquals(listOf(Note(t, 5 * t, 60, 0.8f)), take(litBefore = true) { setSustain(it) })
    }

    /** Control: the MIDI pedal does. */
    @Test
    fun control_thePedalHoldsTheNoteWritten() {
        assertEquals(listOf(Note(t, 5 * t, 60, 0.8f)), take { recordSustain(it) })
    }
}
