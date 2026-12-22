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
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixSteps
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
 * CHERCHE-18, zone « remix »: a separated song too far from the project's tempo to be fitted (less than
 * half, more than twice) plays at its own speed; its length in the project must be the one heard.
 * Red on the frozen code; the control (exactly half: fitted) is green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixTropLoinTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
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
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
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

    private fun secondsCounted(vm: RhythmViewModel): Double = vm.project.value.let { it.remixSteps() * 15.0 / it.tempoBpm }

    /** C18-remix-125: at 200 BPM the song cannot be fitted: it plays as it is, 180 s, and counts as 180 s. */
    @Test
    fun aSongTooFarToBeFittedLastsWhatIsHeard() {
        val vm = songAt90In(200.0)
        repeat(40) { idle() }
        assertEquals("the engine plays the song as separated", 7L, sink.playing)
        assertEquals("seconds of the song in the project", 180.0, secondsCounted(vm), 0.1)
    }

    /** C18-remix-125: the part made « as long as the song » holds all of it. */
    @Test
    fun thePartMadeForItHoldsAllOfIt() {
        val vm = songAt90In(200.0)
        repeat(40) { idle() }
        assertEquals("the engine plays the song as separated", 7L, sink.playing)
        val p = vm.project.value
        assertEquals("seconds of the project's song", 180.0, p.song.sumOf { p.partSteps(it) } * 15.0 / p.tempoBpm, 1.3)
    }

    /** Control: at 180 BPM (exactly twice) the song is fitted: it plays twice as fast and lasts 90 s. */
    @Test
    fun controlASongFittedLastsWhatIsHeard() {
        val vm = songAt90In(180.0)
        waitUntil("the fitted copy never played") { sink.playing == 8L }
        assertEquals("seconds of the song in the project", 90.0, secondsCounted(vm), 0.1)
    }

    private companion object {
        const val SECONDS = 180
    }
}
