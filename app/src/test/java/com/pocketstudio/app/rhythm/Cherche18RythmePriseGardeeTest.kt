package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.RecordTarget
import com.pocketstudio.model.SongPart
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: a take that reaches its longest, said « gardée ». Red on the frozen code; the `control_` test is green. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePriseGardeeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private data class Sent(val type: Int, val value: Float, val a: Int, val b: Int)

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine(private val silent: Boolean) : CommandSink {
        val sent = java.util.concurrent.CopyOnWriteArrayList<Sent>()
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L) sent += Sent(type, value, a, b)
            if (target != 0L || type != CMD_SET_TRANSPORT) return
            if (value > 0f) since = SystemClock.uptimeMillis()
            else {
                if (ended < 0 && since >= 0) ended = frames()
                since = -1L
            }
        }
        override fun micStart(onStart: Boolean, seconds: Int, prerollFrames: Int): Long {
            preroll = prerollFrames
            return 7L
        }
        override fun micStatus(handle: Long): FloatArray = when {
            ended >= 0 -> floatArrayOf(2f, ended.toFloat(), 0.01f)
            since < 0 -> floatArrayOf(0f, 0f, 0f)
            // Two seconds in, the take is full.
            frames() > 96_000 -> floatArrayOf(2f, 48_000f * 1_000, 0f)
            else -> floatArrayOf(1f, frames().toFloat(), if (silent) 0f else 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (silent || i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
        override fun sceneSwaps(): Int = 0
        override fun playPosition(): Double = if (since < 0) -1.0 else (SystemClock.uptimeMillis() - since) * 8.0 / 1000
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

        private companion object {
            const val CMD_SET_TRANSPORT = 5
        }
    }

    @After
    fun end() {
        playing?.let { if (it.transport.value.playing) it.togglePlay() }
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private var playing: RhythmViewModel? = null

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(engine: MicEngine, p: Project, vararg files: String): RhythmViewModel {
        NativeEngine.sink = engine
        val id = "c18-prise-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> until("the sound never loaded") { vm.padSamples.native(f) != null } }
        playing = vm
        return vm
    }

    /** A take that filled up by itself: the project, once what became of it is known. */
    private fun fullTake(silent: Boolean): RhythmViewModel {
        val vm = open(MicEngine(silent), Project())
        val track = vm.micTakeTrack()!!
        vm.recordAudio(track)
        until("the take never ended by itself: ${vm.sampleTask.value}") { vm.notice.value != null }
        until("what became of the take is never known") {
            !vm.takeSaving.value && (vm.sampleTask.value is SampleTask.Failed || vm.project.value.audioTracks.any { it.clip != null })
        }
        pass(300)
        return vm
    }

    @Test
    fun control_aFullTakeIsKeptAndSaidSo() {
        val vm = fullTake(silent = false)
        assertTrue("${vm.notice.value}", vm.notice.value.orEmpty().contains("Elle est gardée"))
        assertTrue(vm.project.value.audioTracks.any { it.clip != null })
    }

    @Test
    fun aFullTakeWithNothingOnItIsNotSaidKept() {
        val vm = fullTake(silent = true)
        assertTrue("the case played: ${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
        assertTrue("no take is kept", vm.project.value.audioTracks.none { it.clip != null })
        assertTrue("still said: « ${vm.notice.value} »", !vm.notice.value.orEmpty().contains("gardée"))
    }

    private companion object {
        const val MARK = "c18-prise-gardee"
    }
}
