package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.viewOfTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23RefairePisteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.play(pitch: Int, from: Double, to: Double) {
        recordPositionForTest = from
        playedClockForTest = from
        synthNoteOn(pitch, 0.8f)
        recordPositionForTest = to
        playedClockForTest = to
        synthNoteOff(pitch)
    }

    /** A take of two keys, its card shown (« Garder », « Refaire »…). */
    private fun RhythmViewModel.takeOfTwoKeys() {
        recordTake(TakeSource.KEYS)
        play(60, 1.0, 2.0)
        play(62, 4.0, 5.0)
        recordTake(TakeSource.KEYS)
        assertEquals(TakePhase.DONE, noteTake.value!!.phase)
    }

    private fun RhythmViewModel.pitches(track: Int) = project.value.viewOfTrack(track).synthNotes.notes.map { it.pitch }

    @Test
    fun redoRecordsOnTheTrackOfTheTake() {
        val vm = vm()
        val first = vm.selectedTrack.value
        vm.addTrack()
        vm.selectTrack(first)
        val other = vm.project.value.instrumentTracks.first { it.id != first }.id
        val before = vm.pitches(other)
        vm.takeOfTwoKeys()
        assertEquals(listOf(60, 62), vm.pitches(first))
        vm.selectTrack(other)
        assertNotNull("the card is still there on the other track", vm.noteTake.value)
        vm.redoTake()
        vm.play(67, 1.0, 2.0)
        vm.recordTake(TakeSource.KEYS)
        assertEquals("the new take is not on the first one's track, it went to the other (${vm.pitches(other)}, before $before)", listOf(67), vm.pitches(first))
    }

    /** Control: on the take's own track, nothing else recording, « Refaire » does what it says. */
    @Test
    fun redoOnTheSameTrackRecordsAgain() {
        val vm = vm()
        val first = vm.selectedTrack.value
        vm.takeOfTwoKeys()
        vm.redoTake()
        vm.play(67, 1.0, 2.0)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(listOf(67), vm.pitches(first))
    }
}
