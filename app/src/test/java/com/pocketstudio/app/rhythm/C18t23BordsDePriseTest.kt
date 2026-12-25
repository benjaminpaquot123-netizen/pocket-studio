package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.viewOfTrack
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23BordsDePriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    /** Bricks A and B (one bar each), the song A B, playing. */
    private fun song(): RhythmViewModel {
        val vm = vm()
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        vm.playingForTest = true
        vm.toggleRecord()
        vm.songPartSwappedForTest(0, onRow())
        return vm
    }

    private fun onRow(step: Int = 0) = IntArray(LiveSlots.COUNT * 3) { i -> when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> step } }

    private fun RhythmViewModel.hits(scene: Int, lane: Int) = project.value.allScenes[scene].drums.lanes[lane].hits.keys

    private fun RhythmViewModel.emptyLane() = (0 until 16).first { lane -> project.value.allScenes.all { it.drums.lanes[lane].hits.isEmpty() } }

    /** Played a third of a sixteenth before the « 1 » of B, while the engine still plays A. */
    @Test
    fun aHitAHairBeforeTheNextPartIsOnItsFirstStep() {
        val vm = song()
        val x = vm.emptyLane()
        vm.recordPositionForTest = 15.7
        vm.hitPad(x)
        assertEquals("nobody played on the first step of A: A ${vm.hits(0, x)}, B ${vm.hits(1, x)}", emptySet<Int>(), vm.hits(0, x))
        assertEquals("on the first step of B", setOf(0), vm.hits(1, x))
    }

    /** Control: the same hit heard once B plays (the output latency) is on B's first step. */
    @Test
    fun theSameHitHeardAfterTheChangeIsOnItsFirstStep() {
        val vm = song()
        val x = vm.emptyLane()
        vm.songPartSwappedForTest(1, onRow(16))
        vm.recordPositionForTest = -0.3
        vm.hitPad(x)
        assertEquals(emptySet<Int>(), vm.hits(0, x))
        assertEquals(setOf(0), vm.hits(1, x))
    }

    private fun RhythmViewModel.notes(track: Int) = project.value.viewOfTrack(track).synthNotes.notes

    /** A key held from 1 to 3 during a take, [meanwhile] in between. */
    private fun RhythmViewModel.held(meanwhile: () -> Unit) {
        recordTake(TakeSource.KEYS)
        recordPositionForTest = 1.0
        synthNoteOn(60, 0.8f)
        meanwhile()
        recordPositionForTest = 3.0
        synthNoteOff(60)
        recordTake(TakeSource.KEYS)
    }

    @Test
    fun aNoteHeldWhileAnotherTrackIsChosenIsWritten() {
        val vm = vm()
        val first = vm.selectedTrack.value
        vm.addTrack()
        vm.selectTrack(first)
        val other = vm.project.value.instrumentTracks.first { it.id != first }.id
        vm.playingForTest = true
        vm.held { vm.selectTrack(other) }
        assertEquals("the note heard is on no track (other: ${vm.notes(other)}, card ${vm.noteTake.value})", listOf(60), vm.notes(first).map { it.pitch })
    }

    /** Control: the same key, the track not changed. */
    @Test
    fun aNoteHeldOnItsTrackIsWritten() {
        val vm = vm()
        vm.playingForTest = true
        vm.held { }
        assertEquals(listOf(60), vm.notes(vm.selectedTrack.value).map { it.pitch })
    }

    /** Control: more than half a sixteenth before the end, the hit stays in the part that ends. */
    @Test
    fun aHitEarlierStaysInThePartThatEnds() {
        val vm = song()
        val x = vm.emptyLane()
        vm.recordPositionForTest = 15.4
        vm.hitPad(x)
        assertEquals(setOf(15), vm.hits(0, x))
        assertEquals(emptySet<Int>(), vm.hits(1, x))
    }
}
