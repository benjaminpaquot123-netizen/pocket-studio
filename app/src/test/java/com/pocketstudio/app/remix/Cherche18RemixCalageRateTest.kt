package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/**
 * CHERCHE-18, zone « remix »: fitting the song to the project's tempo failed once for want of memory.
 * Switching « Caler au tempo » off and on again, on purpose, must try again (or say it again).
 * Red on the frozen code; the controls (a volume moved tries nothing; no failure: made again) are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixCalageRateTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 180 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * SECONDS
        /** Where the song's first beat is (s): every phrase starts on a bar counted from it. */
        var firstBeat = 0.0
        val phrases get() = listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).map { (a, b) -> a + firstBeat to b + firstBeat }
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()
        /** The song the live engine plays (7: as separated, 8: the copy fitted to the tempo). */
        @Volatile var playing = 0L

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 32) stemStart[target] = a  // CMD_STEM_START
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.Stems) playing = sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += start to count
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            val from = frames * k / buckets
            val to = frames * (k + 1) / buckets
            var peak = 0f
            var f = from
            while (f < to) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else 0.1f)); f += 24 }
            peak
        }
        /** Copies asked for, and how many of the first ones fail (no memory). */
        val tries = java.util.concurrent.atomic.AtomicInteger()
        @Volatile var failing = 0
        override fun stemsStretched(handle: Long, ratio: Double): Long = if (tries.incrementAndGet() <= failing) 0L else 8L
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

    private fun open(p: Project): RhythmViewModel {
        val id = "remix-voice-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** A beat alone (no song yet) at [bpm], then a separated song of 180 s at 90 BPM put in it, its tempo kept. */
    private fun songAt90In(bpm: Double): RhythmViewModel {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8)
        val vm = open(Project(tempoBpm = bpm, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0).sanitized())
        val dir = StemStore.dirFor(app, "song-far")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", SECONDS.toDouble(), SongInfo(bpm = 90.0, firstBeat = 0.0, root = 9, minor = true)), null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        assertEquals("the project keeps its tempo", bpm, vm.project.value.tempoBpm, 0.0)
        return vm
    }

    /** The fitting fails once, the app says so. */
    private fun failedOnce(): RhythmViewModel {
        sink.failing = 1
        val vm = songAt90In(120.0)
        waitUntil("the failure was never said") { vm.notice.value?.contains("mémoire") == true }
        assertEquals("tries so far", 1, sink.tries.get())
        vm.dismissNotice()
        return vm
    }

    private fun offAndOn(vm: RhythmViewModel) {
        vm.setRemixFollowTempo(false)
        repeat(30) { idle() }
        vm.setRemixFollowTempo(true)
        repeat(60) { idle(); Thread.sleep(5) }
    }

    /** C18-remix-192: memory freed since, « Caler au tempo » off then on: the song is fitted. */
    @Test
    fun switchedOffAndOnItTriesAgain() {
        val vm = failedOnce()
        offAndOn(vm)
        assertEquals("the engine plays the copy fitted to the tempo", 8L, sink.playing)
    }

    /** C18-remix-192: still no memory: it is said again, never silent. */
    @Test
    fun stillNoMemoryItSaysSoAgain() {
        val vm = failedOnce()
        sink.failing = 99
        offAndOn(vm)
        assertTrue("nothing said: ${vm.notice.value}", vm.notice.value?.contains("mémoire") == true)
    }

    /** Control: after the failure a volume moved tries nothing again (wanted). */
    @Test
    fun controlAVolumeMovedTriesNothing() {
        val vm = failedOnce()
        vm.setStemVolume(0, 0.5f)
        repeat(60) { idle(); Thread.sleep(5) }
        assertEquals("tries", 1, sink.tries.get())
    }

    /** Control: never failed: off then on, the song is fitted again. */
    @Test
    fun controlWithoutFailureItIsFittedAgain() {
        val vm = songAt90In(120.0)
        waitUntil("the fitted copy never played") { sink.playing == 8L }
        offAndOn(vm)
        assertEquals("the engine plays the copy fitted to the tempo", 8L, sink.playing)
    }

    private companion object {
        const val SECONDS = 180
    }
}
