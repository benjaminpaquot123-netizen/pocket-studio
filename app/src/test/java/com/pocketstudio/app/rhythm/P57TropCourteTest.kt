package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch

/** S-80-8: « « Prise trop courte : rien n'a été écrit » ne s'affiche que si rien n'a été écrit. » */
@RunWith(RobolectricTestRunner::class)
class P57TropCourteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var clock = 0
        @Volatile var mark = 0
        /** The phone's memory is full: a sound handed to the engine does not fit. */
        @Volatile var full = false
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            if (full) throw OutOfMemoryError("bench: no memory left")
            return next++
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int,
        ): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun sceneSwaps(): Int = 0
    }

    private val sink = Sink()
    private var latch: CountDownLatch? = null

    @After
    fun tearDown() {
        latch?.countDown()
        BenchMic.unplug()
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "p57-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    /** A take from step 16, [playing] during it, ended while what is heard is still before its first bar (the phone's delay). */
    private fun endedBeforeItsBar(playing: (RhythmViewModel) -> Unit): RhythmViewModel {
        val vm = open(Project(song = List(2) { SongPart(0) }))
        vm.togglePlay()
        idle(100)
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16; sink.mark = 16
        vm.tickPerformance()
        assertTrue("the take runs: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Recording)
        playing(vm)
        sink.clock = 14
        vm.togglePerformance()
        idle(300)
        assertTrue("control: no part of it: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Ready)
        return vm
    }

    private fun words(vm: RhythmViewModel) = vm.notice.value.orEmpty()

    @Test
    fun notesWrittenAreNotSaidToBeNothing() {
        val vm = endedBeforeItsBar { v ->
            v.liveNoteOn(0, 64, 0.8f)
            sink.clock = 18
            v.liveNoteOff(0, 64)
            idle(100)
        }
        assertTrue("control: my note is in the song", vm.project.value.synthNotes.notes.any { it.pitch == 64 })
        assertTrue("a word all the same", words(vm).isNotEmpty())
        assertTrue("« ${words(vm)} », and my note is there", "rien n'a été écrit" !in words(vm))
        vm.undo()
        idle(100)
        assertTrue("↶ takes it away, as said", vm.project.value.synthNotes.notes.none { it.pitch == 64 })
    }

    @Test
    fun control_nothingWrittenIsSaidSo() {
        val vm = endedBeforeItsBar { }
        assertEquals("Prise trop courte : rien n'a été écrit.", words(vm))
    }
}
