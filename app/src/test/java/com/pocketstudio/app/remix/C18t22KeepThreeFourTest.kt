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

/** Lot C18T-22, zone remix: the loop « Garder ce que je viens de jouer » leaves behind. */
@RunWith(RobolectricTestRunner::class)
class C18t22KeepThreeFourTest {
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
}
