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
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** Lot REP-RVM, T12-38: a microphone take and a Live take are « ta prise » too when « Annuler » takes them back. */
@RunWith(RobolectricTestRunner::class)
class RepRvmMicTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A phone's engine as far as a microphone take reads it. */
    private class MicEngine : CommandSink {
        private var next = 1L
        @Volatile private var since = -1L
        @Volatile private var ended = -1L
        @Volatile private var preroll = 0

        private fun frames(): Long = if (ended >= 0) ended else if (since < 0) 0L else (SystemClock.uptimeMillis() - since) * 48L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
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
            else -> floatArrayOf(1f, frames().toFloat(), 0.2f)
        }
        override fun micFinish(handle: Long): FloatArray =
            FloatArray(preroll + frames().toInt()) { i -> if (i < preroll) 0f else (0.25 * sin(2 * PI * 220.0 * i / 48_000)).toFloat() }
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

    private val said get() = tr("Annulé : ta prise. Touche ↷ pour la retrouver.")

    @Test
    fun undoingAMicrophoneTakeSaysMyTake() {
        NativeEngine.sink = MicEngine()
        val id = "rep-rvm-mic-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(song = listOf(SongPart(0))))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        until("the project never opened") { vm.project.value.song.size == 1 }
        vm.setRecordTarget(RecordTarget(song = true, fromPart = 0))
        val track = vm.micTakeTrack()!!
        fun clip() = vm.project.value.audioTracks.firstOrNull { it.id == track }?.clip
        vm.recordAudio(track)
        until("the take never recorded") { vm.audioRecording.value?.waiting == false }
        pass(2_500)
        vm.stopAudioRecording()
        until("the take was never written (notice: ${vm.notice.value})") { clip() != null && !vm.takeSaving.value }
        vm.undo()
        assertNull("the take is taken back", clip())
        assertEquals(said, vm.undoneSaid)
        assertTrue(vm.session.canRedo.value)
    }

    @Test
    fun undoingALiveTakeSaysMyTake() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = null
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        val depth = vm.session.undoDepth
        vm.takeClockForTest = 0
        vm.togglePlay()
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.takeClockForTest = 48
        vm.togglePerformance()
        if (vm.take.value.running) vm.togglePerformance()
        pass(500)
        assertEquals("the take is one step (notice: ${vm.notice.value})", depth + 1, vm.session.undoDepth)
        if (vm.transport.value.playing) vm.togglePlay()
        vm.undo()
        assertEquals(said, vm.undoneSaid)
    }
}
