package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.viewOfTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-35: « Refaire » on the card of a finished take. */
@RunWith(RobolectricTestRunner::class)
class C18t35RefaireTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A microphone that opens and waits: enough for « ● Enregistrer » to be on. */
    private class Mic : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long = 7L
        override fun micStatus(handle: Long): FloatArray = floatArrayOf(1f, 4_800f, 0.2f)
        override fun micFinish(handle: Long): FloatArray = FloatArray(4_800)
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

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
    fun redoWhileTheMicrophoneRecordsNeverErasesTheMelody() {
        val vm = vm()
        val track = vm.selectedTrack.value
        vm.takeOfTwoKeys()
        assertEquals(listOf(60, 62), vm.pitches(track))
        NativeEngine.sink = Mic()
        vm.recordAudio(vm.micTakeTrack()!!)
        assertNotNull("the microphone's take is on", vm.audioRecording.value)
        assertNotNull("the card of the keys' take is still there", vm.noteTake.value)
        vm.redoTake()
        idle()
        val kept = vm.pitches(track)
        val began = vm.recording.value
        // The microphone's watch ends with the test, before its false engine goes.
        vm.cancelAudioRecording()
        idle()
        assertTrue("the two notes are gone ($kept) and no new take began", began || kept == listOf(60, 62))
    }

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
