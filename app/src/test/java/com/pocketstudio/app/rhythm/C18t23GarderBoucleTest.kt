package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Note
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23GarderBoucleTest {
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

    /** The loop made longer again by hand since: that length is the user's, it stays. */
    @Test
    fun aLengthChosenSinceStays() {
        val vm = vm()
        val before = vm.project.value.synthNotes
        vm.touch(60, 100.0, 102.0)
        vm.touch(62, 150.0, 152.0)
        vm.keepPlayed(TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        vm.replaceNoteClip(clip.withSteps(clip.steps * 2), null)
        vm.redoTake()
        assertEquals("only the notes go", before.notes, vm.project.value.synthNotes.notes)
        assertEquals(clip.steps * 2, vm.project.value.synthNotes.steps)
    }

    /** A note written since past the old end: the loop stays long enough to play it. */
    @Test
    fun aNoteWrittenSincePastTheOldEndStaysHeard() {
        val vm = vm()
        val before = vm.project.value.synthNotes
        vm.touch(60, 100.0, 102.0)
        vm.touch(62, 150.0, 152.0)
        vm.keepPlayed(TakeSource.KEYS)
        val clip = vm.project.value.synthNotes
        val mine = Note(before.ticks + 13, 9, 85, 0.33f)
        vm.replaceNoteClip(clip.copy(notes = clip.notes + mine), null)
        vm.redoTake()
        assertEquals(before.notes + mine, vm.project.value.synthNotes.notes)
        assertEquals(clip.steps, vm.project.value.synthNotes.steps)
    }
}
