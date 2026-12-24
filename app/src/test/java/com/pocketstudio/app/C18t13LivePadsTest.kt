package com.pocketstudio.app

import com.pocketstudio.app.padlive.*
import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-13: headphones out during a Pad Live take (C18-live-79). */
@RunWith(RobolectricTestRunner::class)
class C18t13LivePadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    /** [atOnce] false: as the engine does, the take ends on the next bar line only ([barLine]). */
    private class Recorder(private val frames: Int, private val atOnce: Boolean = true) : ResampleSource {
        @Volatile var asked = false
        fun barLine() { if (asked) state = 2 }
        @Volatile var state = 0
        var refuse = false
        override fun start(seconds: Int): Long { state = 0; return if (refuse) 0L else 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { asked = true; if (atOnce) state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** Headphones out, a call, « Arrêter » of the notification: a take being recorded ends and is kept, as with « Tout couper ». */
    @Test
    fun headphonesOutDuringATakeEndsTheTake() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        vm.togglePlay()
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        val service = org.robolectric.Robolectric.buildService(com.pocketstudio.app.playback.PlaybackService::class.java).create().get()
        service.player.onStop()
        settle()
        assertEquals("the music stopped", false, vm.transport.value.playing)
        assertTrue("still said recording: ${vm.padLive.played.ui.value}", vm.padLive.played.ui.value is PlayedTakeUi.Done)
        service.onDestroy()
    }

    /** Headphones out, app away: the engine is only stopped once the take reached its bar line, else it stays « en train de finir ». */
    @Test
    fun appAwayTheEngineStopsOnceTheTakeIsOver() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt(), atOnce = false)
        val vm = live()
        val takeAtStop = mutableListOf<PlayedTakeUi>()
        vm.engineStopForTest = { takeAtStop += vm.padLive.played.ui.value }
        vm.padLive.played.sourceForTest = recorder
        vm.togglePlay()
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.visible = false
        val service = org.robolectric.Robolectric.buildService(com.pocketstudio.app.playback.PlaybackService::class.java).create().get()
        service.player.onStop()
        waitFor("the take asked to end") { recorder.asked }
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        assertEquals("the engine stopped under the take", emptyList<PlayedTakeUi>(), takeAtStop)
        recorder.barLine()
        waitFor("the engine stopped") { takeAtStop.isNotEmpty() }
        assertTrue("the take at the engine's stop: $takeAtStop", takeAtStop.single() is PlayedTakeUi.Done)
        service.onDestroy()
    }

    /** No bar line comes: the engine is stopped all the same. */
    @Test
    fun appAwayTheEngineNeverWaitsForever() {
        val recorder = Recorder(96_000, atOnce = false)
        val vm = live()
        var stops = 0
        vm.engineStopForTest = { stops++ }
        vm.padLive.played.sourceForTest = recorder
        vm.togglePlay()
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.visible = false
        val service = org.robolectric.Robolectric.buildService(com.pocketstudio.app.playback.PlaybackService::class.java).create().get()
        service.player.onStop()
        waitFor("the engine stopped") { stops == 1 }
        recorder.barLine()
        waitFor("the take over") { vm.padLive.played.ui.value !is PlayedTakeUi.Ending }
        service.onDestroy()
    }
}
