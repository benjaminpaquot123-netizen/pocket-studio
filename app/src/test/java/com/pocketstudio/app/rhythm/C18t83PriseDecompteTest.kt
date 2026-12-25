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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-397 and 398: a take still waiting for its « 1 » ends with the music, and the two ▶ of the top bar both end a take. */
@RunWith(RobolectricTestRunner::class)
class C18t83PriseDecompteTest {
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
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long { preroll = prerollFrames; began = -1L; ended = -1L; armed = true; return 7L }
        override fun micStatus(handle: Long): FloatArray {
            follow()
            return floatArrayOf(if (began < 0) 0f else if (ended >= 0) 2f else 1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray = FloatArray(preroll + frames().toInt()) { 0.2f }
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

    @After
    fun end() {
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
        until("the project never opened") { vm.project.value.song.size == 2 }
        vm.setRecordTarget(RecordTarget(song = true, fromPart = 1))
        return vm
    }

    private fun RhythmViewModel.countingIn(): RhythmViewModel = apply {
        recordAudio(micTakeTrack()!!)
        until("the count-in never started") { audioRecording.value?.let { it.waiting && it.beatsLeft > 0 } == true }
        assertTrue("the music counts in", transport.value.playing)
    }

    @Test
    fun control_aStopOnceTheTakeRecordsEndsIt() {
        val vm = open().countingIn()
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        pass(1_000)
        vm.togglePart()
        pass(300)
        assertFalse(vm.transport.value.playing)
        assertNull("the take ends with the music", vm.audioRecording.value)
    }

    @Test
    fun aStopDuringTheCountInEndsTheTake() {
        val vm = open().countingIn()
        vm.togglePart()
        pass(300)
        assertFalse("the music stops", vm.transport.value.playing)
        assertNull("the music is stopped, the take still waits", vm.audioRecording.value)
    }

    @Test
    fun aStopDuringTheCountInNeverRecordsAtTheNextPlay() {
        val vm = open().countingIn()
        vm.toggleWholeSong()
        pass(300)
        assertFalse("the music stops", vm.transport.value.playing)
        vm.toggleWholeSong()
        pass(6_000)
        assertFalse("▶ touched only to listen records the microphone", vm.audioRecording.value?.waiting == false)
    }

    @Test
    fun control_withoutALoopThePlaySongButtonStopsTheTake() {
        val vm = open().countingIn()
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        engine.transport.clear()
        vm.toggleWholeSong()
        pass(300)
        assertEquals("one stop, no new start", listOf(0), engine.transport.toList())
    }

    @Test
    fun withTheLoopLitThePlaySongButtonStopsTheMicrophoneTake() {
        val vm = open()
        vm.togglePart(); pass(200); vm.togglePart(); pass(200)
        assertTrue("the loop stays lit", vm.loopPart.value)
        vm.countingIn()
        until("never recorded") { vm.audioRecording.value?.waiting == false }
        engine.transport.clear()
        vm.toggleWholeSong()
        pass(300)
        assertEquals("one stop, no new start", listOf(0), engine.transport.toList())
    }

    @Test
    fun withTheLoopLitThePlaySongButtonStopsTheNotesTake() {
        val vm = open(sound = false)
        vm.togglePart(); vm.togglePart()
        assertTrue("the loop stays lit", vm.loopPart.value)
        vm.toggleRecord()
        assertTrue("a take runs, the open part plays", vm.recording.value && vm.transport.value.playing)
        vm.toggleWholeSong()
        assertFalse("the take ended", vm.recording.value)
        assertFalse("« ▶ le morceau » stops the take's music, it does not start the song", vm.transport.value.playing)
    }

    @Test
    fun withTheLoopLitThePlaySongButtonStopsTheTakeStillWaiting() {
        val vm = open()
        vm.togglePart(); pass(200); vm.togglePart(); pass(200)
        assertTrue("the loop stays lit", vm.loopPart.value)
        vm.countingIn()
        engine.transport.clear()
        vm.toggleWholeSong()
        pass(300)
        assertEquals("one stop, no new start", listOf(0), engine.transport.toList())
        assertNull("the take ends with the music", vm.audioRecording.value)
    }

    @Test
    fun bothPlaysShowStopWhileATakeRuns() {
        for (loop in listOf(false, true))
            assertEquals("loop $loop", com.pocketstudio.app.ui.NamedPlays(part = true, song = true),
                com.pocketstudio.app.ui.namedPlays(playing = true, loopPart = loop, hasSong = true, takeOn = true))
    }

    @Test
    fun control_withoutATakeOnlyOneOfThePlaysShowsStop() {
        for (loop in listOf(false, true))
            assertEquals("loop $loop", com.pocketstudio.app.ui.NamedPlays(part = loop, song = !loop),
                com.pocketstudio.app.ui.namedPlays(playing = true, loopPart = loop, hasSong = true, takeOn = false))
        assertEquals("the music stopped", com.pocketstudio.app.ui.NamedPlays(part = false, song = false),
            com.pocketstudio.app.ui.namedPlays(playing = false, loopPart = true, hasSong = true, takeOn = true))
    }
}
