package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * CHERCHE-18, zone « remix »: what is asked while the song is still being read or fitted to the project's tempo:
 * sharing it, exporting it track by track, cutting it to a pad.
 */
@RunWith(RobolectricTestRunner::class)
class C18t52CutWhileReadingTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        /** How many sounds were made. */
        var made = 0
        private var engines = 100L
        private var copies = 7L
        /** The songs asked for, by their folder's name. */
        val loads = ArrayList<String>()
        /** What the reading of the song waits for. */
        var loadGate: CountDownLatch? = null

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            synchronized(this) { made++ }
            return 1L
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = ++engines
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        override fun stemsLoad(paths: Array<String>): Long {
            val song = File(paths[0]).parentFile!!.name
            synchronized(this) { loads += song }
            if (loads.first() == song) loadGate?.await(30, TimeUnit.SECONDS)
            return 7L
        }
        override fun stemsFromPcm(data: FloatArray): Long = 9L
        override fun stemsFrames(handle: Long): Long = 48_000L * 60
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(count.toInt() * 2) { 0.2f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.2f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = synchronized(this) { ++copies }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.loadGate?.countDown()
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    /** A separated song on the phone, as the separation leaves it. */
    private fun song(id: String, bpm: Double = 120.0): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, id, 60.0, SongInfo(bpm = bpm, firstBeat = 0.0, root = 9, minor = true))
    }

    /** A project of its own (a kick), at [bpm]: a song put in it follows its tempo. */
    private fun open(bpm: Double = 120.0): RhythmViewModel {
        val drums = DrumPattern().toggle(0, 0)
        val id = "attente-${System.nanoTime()}"
        store.save(id, Project(name = id, tempoBpm = bpm, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0, song = listOf(SongPart(0, bars = 4))).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** [seconds] of the app's own clock (its waits run on it), a few seconds for real. */
    private fun pass(seconds: Int) = repeat(seconds * 20) { idle(); Thread.sleep(2) }

    /** « → Pad », its pad chosen, while the song is read or after: whether a sound was made or a word said. */
    private fun cutToAPad(held: Boolean): Boolean {
        if (held) sink.loadGate = CountDownLatch(1)
        val vm = open(bpm = 120.0)
        vm.useSong(song("chanson"))
        waitUntil("the song was never asked for") { synchronized(sink) { sink.loads.isNotEmpty() } }
        if (!held) waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        pass(1)
        val before = vm.notice.value
        synchronized(sink) { sink.made = 0 }
        vm.stemToPad(3, 1)
        vm.confirmStemPad(5)
        var said = vm.sampleTask.value !is SampleTask.Idle
        repeat(40) { idle(); Thread.sleep(2); if (vm.sampleTask.value !is SampleTask.Idle || vm.notice.value != before) said = true }
        sink.loadGate?.countDown()
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        pass(1)
        return said || synchronized(sink) { sink.made > 0 }
    }

    @Test fun aCutAskedWhileTheSongIsReadIsAnswered() = assertTrue("the pad was chosen, nothing came and nothing was said", cutToAPad(held = true))
    @Test fun aCutAskedOnceTheSongIsReadIsAnswered() = assertTrue("the pad was chosen, nothing came and nothing was said", cutToAPad(held = false))
}
