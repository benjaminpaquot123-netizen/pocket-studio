package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Lot P-57: live takes whose pads are real sounds, the clock in the test's hands (bench of [C18tN10PadManquantTest]). */
abstract class P57PadBench {
    protected val app: Application = ApplicationProvider.getApplicationContext()

    protected class Silent : CommandSink {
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

    protected val sink = Silent()
    private var store = ViewModelStore()
    private var opened: RhythmViewModel? = null

    @After
    fun noEngine() {
        opened?.let {
            it.livePadsSoundingForTest = emptySet()
            it.stop()
            settle { it.sampleTask.value !is SampleTask.Busy && it.padsWritings.none { w -> w.job?.isActive == true } }
        }
        close()
        NativeEngine.sink = null
    }

    /** The project closed, as the phone does when its screen goes for good. */
    protected fun close() {
        store.clear()
        opened = null
        // The main thread goes on as on a phone: a save under way at the close ends on it.
        settle { kotlinx.coroutines.runBlocking { ClosingSaves.awaitIdle(1) } }
    }

    /** The app killed as the project closes: only what is on the disk right then is left, nothing of the memory. */
    protected fun killedAtClose() {
        store.clear()
        opened = null
        val folder = File(app.filesDir, "projects")
        val then = File(app.cacheDir, "p57-then").apply { deleteRecursively() }
        // A save renames its temporary file under the copy: gone is not a fault, any other failure is.
        folder.walkTopDown().onFail { f, e -> if (f.exists()) throw e }.forEach { f ->
            val to = File(then, f.relativeTo(folder).path)
            if (f.isDirectory) to.mkdirs()
            else try {
                to.parentFile?.mkdirs()
                f.copyTo(to, overwrite = true)
            } catch (e: java.io.IOException) {
                if (f.exists()) throw e
            }
        }
        settle { kotlinx.coroutines.runBlocking { ClosingSaves.awaitIdle(1) } }
        // What the memory had to say is said to nobody.
        KeptTake.lastWord("nobody", emptySet())
        folder.deleteRecursively()
        then.copyRecursively(folder)
        then.deleteRecursively()
    }

    protected fun idle() = shadowOf(Looper.getMainLooper()).idle()

    protected fun settle(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            idle()
            Thread.sleep(10)
        }
        idle()
    }

    protected fun open(): RhythmViewModel {
        store = ViewModelStore()
        return RhythmViewModel(app).also {
            opened = it
            store.put("rhythm", it)
        }
    }

    protected fun sound(vm: RhythmViewModel, name: String, seconds: Int = 1): String {
        val rate = 48_000
        val tone = FloatArray(rate * seconds) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * (200 + name.length * 13) * i / rate).toFloat() }
        val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), name)
        vm.padSamples.register(prepared)
        return sample.file
    }

    /** A pad changed as the app does it: the project, then the engine told ([RhythmViewModel.pushLive]). */
    protected fun changePad(vm: RhythmViewModel, pad: Int, clip: LiveClip) {
        vm.session.edit { it.copy(live = it.live.with(pad, clip)) }
        vm.pushLive()
    }

    /** Two parts and two pads with real sounds (loops of one bar), the song stopped. */
    protected fun ready(change: (LiveClip) -> LiveClip = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
        sink.clock = -1
        sink.mark = -1
        val vm = open()
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        listOf(0, 1).forEach { pad ->
            val clip = change(LiveClip(sound(vm, "Son $pad"), "Son $pad", beats = 4))
            vm.session.edit { it.copy(live = it.live.with(pad, clip)) }
        }
        idle()
        return vm
    }

    /** A take records from step 16. */
    protected fun begin(vm: RhythmViewModel) {
        if (!vm.transport.value.playing) vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
    }

    /** « Fin » touched at step [at]; its pads are not written yet ([written]). */
    protected fun end(vm: RhythmViewModel, at: Int = 80) {
        sink.clock = at
        vm.togglePerformance()
        assertTrue("the take is written: ${vm.take.value}", vm.take.value is TakeUi.Done)
    }

    protected fun touch(vm: RhythmViewModel, at: Int, pad: Int) {
        sink.clock = at
        vm.toggleLive(pad)
    }

    protected fun written(vm: RhythmViewModel) = settle { vm.padsWritings.none { it.job?.isActive == true } && vm.sampleTask.value !is SampleTask.Busy }

    protected fun padTracks(p: Project) = p.audioTracks.filter { it.name == "Pads live" }
}

@RunWith(RobolectricTestRunner::class)
class P57PadBenchTest : P57PadBench() {
    /** Control of the bench: a pad played in a take is on its track, and its record says how it played. */
    @Test
    fun control_aPadPlayedIsWrittenAndRecorded() {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        written(vm)
        val take = PerfExport.takeOf(vm.project.value)!!
        assertEquals(listOf(0), take.pads)
        assertEquals(32.0, take.spans.single().from, 0.01)
        assertEquals(80.0, take.spans.single().until, 0.01)
    }
}
