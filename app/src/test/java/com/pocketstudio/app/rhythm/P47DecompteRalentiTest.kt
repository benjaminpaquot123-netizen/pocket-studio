package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** P-47, S-13-4: the tempo slowed down while a long voice take counts in. */
@RunWith(RobolectricTestRunner::class)
class P47DecompteRalentiTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine as a microphone take reads it: armed until the « 1 » (Engine.cpp: a stop leaves an armed take armed), 2 s a bar. */
    private class MicEngine : CommandSink {
        private var next = 1L
        val transport = mutableListOf<Int>()
        @Volatile private var zero = -1L
        @Volatile private var began = -1L
        @Volatile private var ended = -1L
        @Volatile private var armed = false
        @Volatile private var preroll = 0
        @Volatile private var room = Long.MAX_VALUE

        private fun now() = SystemClock.uptimeMillis()
        private fun follow() { if (armed && zero in 0..now() && began < 0) began = zero }
        private fun frames(): Long = if (began < 0) 0L else ((if (ended >= 0) ended else now()) - began) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L || type != 5) return
            transport += if (value > 0f) 1 else 0
            follow()
            if (value > 0f) zero = now() + a * 2_000L
            else {
                if (began >= 0 && ended < 0) ended = now()
                zero = -1L
            }
        }
        val opened = java.util.concurrent.atomic.AtomicInteger()
        val closed = java.util.concurrent.atomic.AtomicInteger()
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long { opened.incrementAndGet(); preroll = prerollFrames; room = seconds * 48_000L; began = -1L; ended = -1L; armed = true; return 7L }
        override fun micStatus(handle: Long): FloatArray {
            follow()
            return floatArrayOf(if (began < 0) 0f else if (ended >= 0 || frames() >= room) 2f else 1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray = FloatArray(48_000) { 0.2f }.also { closed.incrementAndGet() }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (zero < 0) -1.0 else (now() - zero) * 8.0 / 1000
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

    private val engine = MicEngine()
    private var opened: RhythmViewModel? = null

    @After
    fun end() {
        // Every microphone closed and every take written: nothing in the background still needs the engine.
        opened?.let { vm ->
            if (vm.audioRecording.value != null) vm.cancelAudioRecording()
            until("a take is still being written") { !vm.takeSaving.value && engine.opened.get() == engine.closed.get() }
        }
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    /** A song of two parts, takes on the song from its second part. */
    private fun open(sound: Boolean = true): RhythmViewModel {
        if (sound) NativeEngine.sink = engine
        val id = "c18t83-count-${System.nanoTime()}"
        val a = DrumPattern().toggle(0, 0)
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(scenes = listOf(Scene("A", a), Scene("B", a)), scene = 0, drums = a, song = listOf(SongPart(0), SongPart(1))))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        opened = vm
        until("the project never opened") { vm.project.value.song.size == 2 }
        vm.setRecordTarget(RecordTarget(song = true, fromPart = 1))
        return vm
    }

    private fun RhythmViewModel.countingIn(): RhythmViewModel = apply {
        recordAudio(micTakeTrack()!!)
        until("the count-in never started") { audioRecording.value?.let { it.waiting && it.beatsLeft > 0 } == true }
        assertTrue("the music counts in", transport.value.playing)
    }

    /** 64 bars at 120 BPM last 128 s, 171 s at 90: still recording at 140 s. */
    @Test
    fun aTempoSlowedInTheCountInLeavesTheTakeItsBars() {
        val vm = open().countingIn()
        vm.setTempo(90.0)
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        pass(140_000)
        assertNotNull("the take ended too early", vm.audioRecording.value)
    }

    /** 64 bars at 90 BPM last 170.67 s: the end of the last one is recorded too. */
    @Test
    fun theLastBarIsRecordedToItsEnd() {
        val vm = open().countingIn()
        vm.setTempo(90.0)
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        pass(170_300)
        assertNotNull("the end of the last bar is cut", vm.audioRecording.value)
        pass(3_000)
        assertNull("the take never ends", vm.audioRecording.value)
    }

    /** Control: a take still ends by itself once its bars are full. */
    @Test
    fun control_aTakeStillEndsOnceItsBarsAreFull() {
        val vm = open().countingIn()
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        pass(135_000)
        assertNull("the take never ends", vm.audioRecording.value)
    }
}
