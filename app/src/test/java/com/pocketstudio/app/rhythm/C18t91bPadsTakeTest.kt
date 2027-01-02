package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Lot C18T-91B: takes played on the Live page and what they leave in the song. */
@RunWith(RobolectricTestRunner::class)
class C18t91bPadsTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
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
    private val sink = Silent()

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun settle(vm: RhythmViewModel, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** A song of two parts, two sounds on the live pads, the music playing. */
    private fun live(prepare: (RhythmViewModel) -> Unit = {}): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        prepare(vm)
        shadowOf(Looper.getMainLooper()).idle()
        vm.togglePlay()
        return vm
    }

    /** One take of four bars from step [from], with pad [pad] tapped in it (null: none). */
    private fun take(vm: RhythmViewModel, from: Int, pad: Int?) {
        sink.clock = from + 5
        vm.togglePerformance()
        sink.clock = from + 16
        sink.mark = from + 16
        vm.tickPerformance()
        assertTrue("the take runs: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.clock = from + 17
        if (pad != null) vm.toggleLive(pad)
        sink.clock = from + 80
        vm.togglePerformance()
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
    }

    private fun padsTrack(p: Project) = p.audioTracks.firstOrNull { it.name == "Pads live" }

    private fun written(vm: RhythmViewModel) {
        settle(vm) { padsTrack(vm.project.value) != null }
        assertNotNull("the pads are kept: ${vm.sampleTask.value}, ${vm.notice.value}", padsTrack(vm.project.value))
    }

    /** Eight audio tracks, seven of them with a sound: the pads of the take go on the empty one, the seven keep theirs. */
    @Test
    fun thePadsOfATakeUseAnEmptyAudioTrack() {
        val vm = live { v ->
            repeat(8) { v.addAudioTrack() }
            v.session.edit { p ->
                p.copy(audioTracks = p.audioTracks.mapIndexed { i, t -> if (i == 4) t else t.copy(clip = AudioClip("taken-$i.wav", "Son $i", seconds = 2.0)) })
            }
        }
        val before = vm.project.value.audioTracks
        assertEquals("tracks", AudioTrack.MAX, before.size)
        assertEquals("the empty one", listOf(4), before.indices.filter { before[it].clip == null })
        take(vm, 0, pad = 0)
        settle(vm) { vm.project.value.audioTracks[4].clip != null || vm.notice.value != null }
        val after = vm.project.value.audioTracks
        assertNotNull("said: ${vm.notice.value}", after[4].clip)
        assertEquals("the seven others", before.filterIndexed { i, _ -> i != 4 }, after.filterIndexed { i, _ -> i != 4 })
    }
}
