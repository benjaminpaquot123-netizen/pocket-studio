package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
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

/**
 * Lot P-55, S-padlive-10: « Le compteur de mesures d'une prise arrêtée à la limite finit à 16 sans passer par 17, et la même
 * longueur s'affiche partout. » (The Live settings' own words: RepPadliveLoopLengthTest.)
 */
@RunWith(RobolectricTestRunner::class)
class P55LimiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place: the sounds made (their size) and the audio clips an export installs. */
    private class Sink : CommandSink {
        private var next = 1L
        val created = HashMap<Long, Int>()
        val exportClips = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target != 0L && kind == CommandSink.Install.AudioClip && sample != 0L) exportClips += sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++.also { created[it] = data.size }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 96_000).toLong() / 2
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private class Recorder(@Volatile var frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long = 7L
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) {
            state = 2
        }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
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

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun vm(recorder: ResampleSource? = null, beats: Int = 4) = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padLive.played.sourceForTest = recorder
        vm.session.edit { p ->
            p.copy(tempoBpm = 120.0, beatsPerBar = beats, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", beats)))
        }
    }

    @Test
    fun aTakeStoppedAtItsLimitCountsToSixteenNeverSeventeen() {
        // 16 bars of 4/4 at 120: 32 s. The engine is asked for a second more: the bar line may come late.
        val recorder = Recorder(30 * 48_000)
        val vm = vm(recorder, 4)
        vm.padLive.played.press()
        recorder.state = 1
        val said = ArrayList<Int>()
        fun look() = (vm.padLive.played.ui.value as? PlayedTakeUi.Recording)?.let { if (said.lastOrNull() != it.bars) said += it.bars }
        waitFor("recording") { look(); said.isNotEmpty() }
        for (tenth in 300..330) {
            recorder.frames = tenth * 4_800
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
            look()
        }
        recorder.state = 2
        waitFor("the take") { look(); vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals("the bars counted", listOf(15, 16), said)
        assertEquals(PlayedTakeUi.Done(16), vm.padLive.played.ui.value)
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("on its pad") { vm.project.value.live.at(1) != null }
        assertEquals("the pad's length, in beats", 64, vm.project.value.live.at(1)!!.beats)
    }
}
