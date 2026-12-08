package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/**
 * Lot C03, LP-60: the live pads played during a take come back as an audio track « Pads live ». Acceptance: when I
 * have recorded a take of pads, its clip in Structure shows the waveform and its cell on the Live page is not empty.
 * Guard for the waveform half (not reproduced: the peaks reach Structure's rows). The Live cell half is blocked outside
 * this lot: project-model Live.kt cellHasContent never counts a song clip (song = true) as a cell's content.
 */
@RunWith(RobolectricTestRunner::class)
class PadsLiveTakeShownTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine as far as the take needs it: its clock ([clock], in sixteenths), samples made, nothing played. */
    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        /** Where the engine marked the take's start in the song (the bar line after it was armed). */
        @Volatile var mark = -1
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** A take of the Live page where pad 0 (a real sound) played from step 32 to 48; the pads written as « Pads live ». */
    private fun padsTake(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val sink = Silent()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Batterie")
        vm.padSamples.register(prepared)
        vm.session.edit { it.copy(live = it.live.with(0, LiveClip(sample.file, "Batterie", beats = 4))) }
        vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        sink.clock = 20
        vm.toggleLive(0)
        sink.clock = 40
        vm.togglePerformance()
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && vm.project.value.audioTracks.none { it.name == "Pads live" }) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
        return vm
    }

    @Test
    fun thePadsTakeClipShowsItsWaveformInStructure() {
        val vm = padsTake()
        val track = vm.project.value.audioTracks.firstOrNull { it.name == "Pads live" }
        assertNotNull("the pads of the take are kept: ${vm.sampleTask.value}", track)
        val row = com.pocketstudio.app.ui.timelineRows(vm.project.value, vm.sampleInfo.value).first { it.key == SongPart.audio(track!!.id) }
        assertTrue("its clip is shown where it plays: ${row.spans}", row.spans.orEmpty().any { it.isNotEmpty() })
        val peaks = row.peaks
        assertNotNull("its clip has a waveform", peaks)
        assertTrue("…which is not flat", peaks!!.any { it > 0.01f })
    }
}
