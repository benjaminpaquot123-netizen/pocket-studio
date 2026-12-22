package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the loop « Garder ce que je viens de jouer » leaves behind. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixGarderTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = false }
    }

    /** Key [pitch] held from sixteenth [from] to [to] of the free clock: no take, the music stopped. */
    private fun RhythmViewModel.touch(pitch: Int, from: Double, to: Double) {
        playedClockForTest = from
        synthNoteOn(pitch, 0.8f)
        playedClockForTest = to
        synthNoteOff(pitch)
    }

    @Test
    fun whatIsKeptInThreeFourLoopsOnWholeBars() {
        val vm = vm()
        vm.setBeatsPerBar(3)
        val bar = vm.project.value.stepsPerBar
        assertEquals("a bar of 3/4", 12, bar)
        // Two bars and a bit, then the third bar.
        vm.touch(60, 100.0, 102.0)
        vm.touch(62, 113.0, 115.0)
        vm.touch(64, 126.0, 128.0)
        vm.keepPlayed(TakeSource.KEYS)
        val notes = vm.project.value.synthNotes
        assertEquals("the three notes are kept", 3, notes.notes.size)
        assertTrue("the loop holds the three bars played: ${notes.steps}", notes.steps >= 3 * bar)
        assertEquals("the melody's loop is not whole bars of 3/4 (${notes.steps} sixteenths)", 0, notes.steps % bar)
    }

    @Test
    fun takingAwayWhatWasKeptGivesTheLoopBack() {
        val vm = vm()
        val before = vm.project.value.synthNotes
        // Four bars played freely over a loop of one.
        vm.touch(60, 100.0, 102.0)
        vm.touch(62, 150.0, 152.0)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the loop grew to hold them", vm.project.value.synthNotes.steps > before.steps)
        // « Enlever », on the card.
        vm.redoTake()
        assertEquals("nothing of it is left", before.notes, vm.project.value.synthNotes.notes)
        assertEquals("« Enlever » leaves the loop longer, silent at its end", before.steps, vm.project.value.synthNotes.steps)
    }
}
