package com.pocketstudio.app.rvm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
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

/**
 * REV-224: « Après un échec des pics, l'aperçu revient au prochain essai, il ne reste pas vide pour toujours. »
 * The waveform reads fail (reads gone wrong); once they work again, the next touch on the remix brings
 * the waveforms. The reads fail for as long as the test says, not once: loading a song asks for its
 * waveforms twice, and a single failure was used up by the first ask whenever it ended before the second.
 */
@RunWith(RobolectricTestRunner::class)
class RvmOverviewRetryTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        @Volatile var peaksFail = true
        @Volatile var peaksCalls = 0
        /**
         * Replay of the CI red (run 1005): true makes the failed read end before the load asks for
         * the waveforms a second time, as when the worker fails before the main thread suspends.
         */
        @Volatile var failedReadEndsFirst = false
        @Volatile private var loads = 0
        var landed = false
            private set
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (!failedReadEndsFirst || landed || loads == 0 || Looper.myLooper() != Looper.getMainLooper()) return
            // The load is sending the remix, between its two asks: the worker fails its read...
            val until = System.currentTimeMillis() + 100
            while (peaksCalls == 0 && System.currentTimeMillis() < until) Thread.sleep(1)
            if (peaksCalls == 0) return  // not asked yet (the command before the first ask)
            landed = true
            // ... and the failed read lands now, before the second ask.
            repeat(20) {
                Thread.sleep(5)
                shadowOf(Looper.getMainLooper()).idle()
            }
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++.also { loads++ }
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        @Synchronized override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray {
            peaksCalls++
            if (peaksFail) error("read failed")
            return FloatArray(buckets) { 0.5f }
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-rev224")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    @Test
    fun theWaveformsComeBackOnTheNextTryAfterOneFailedRead() {
        val id = "rev224-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.useSong(stemSet())
        waitUntil("the stems never loaded") { !vm.remixLoading.value && sink.peaksCalls > 0 }
        repeat(10) { idle() }
        assertNull("the reads failed: no waveform yet", vm.stemOverview.value)
        // Reading works again. The next try: any touch on the remix (here a stem's volume).
        sink.peaksFail = false
        vm.setStemVolume(0, 0.8f)
        waitUntil("the waveforms never came after the failed reads") { vm.stemOverview.value != null }
        assertNotNull(vm.stemOverview.value)
    }

    @Test
    fun theWaveformsStayAwayWhenTheFailedReadEndsBeforeTheLoadAsksAgain() {
        sink.failedReadEndsFirst = true
        theWaveformsComeBackOnTheNextTryAfterOneFailedRead()
        assertTrue("the failed read never ended before the load asked again: nothing was replayed", sink.landed)
    }
}
