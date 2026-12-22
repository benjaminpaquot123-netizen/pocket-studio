package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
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
import com.pocketstudio.model.partSteps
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
 * CHERCHE-18, zone « remix »: « La basse en notes » on the 303, for a song in three beats and a long brick. The
 * 303 loops its line: a line that is not a whole number of bars leaves the song's bars at its second pass.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixBasseTroisTempsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 60 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 60
        /** Where the song's first beat is (s): every phrase starts on a bar counted from it. */
        var firstBeat = 0.0
        val phrases get() = listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).map { (a, b) -> a + firstBeat to b + firstBeat }
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        /** The bass: an A of half a beat on every beat (120: a beat every 24 000 frames). */
        fun bass(frame: Long): Float = if (frame % 24_000 < 12_000) (0.5 * sin(2 * Math.PI * 55 * frame / 48_000.0)).toFloat() else 0f

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 32) stemStart[target] = a  // CMD_STEM_START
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

        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += start to count
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 1) bass(start + i / 2) else 0.1f }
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

    /** A separated song on the phone, as the separation leaves it. */
    private fun stemSet(firstBeat: Double): StemSet {
        val dir = StemStore.dirFor(app, "song-r2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 60.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true))
    }

    /** One brick of [bars] bars, [beats] beats a bar, the kick on its first beat. */
    private fun beat(beats: Int, bars: Int): Project {
        val drums = DrumPattern(steps = 4 * beats).toggle(0, 0)
        return Project(
            tempoBpm = 120.0, beatsPerBar = beats, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Couplet")), scene = 0,
            song = listOf(SongPart(0, bars = bars)),
        ).sanitized()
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

    private fun withSong(vm: RhythmViewModel, firstBeat: Double = 0.0): StemSet {
        val set = stemSet(firstBeat)
        vm.useSong(set, null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    /** « La basse en notes » → the 303, the brick shown: the length of the line it writes, in steps. */
    private fun lineOf(beats: Int, bars: Int): Int {
        val vm = open(beat(beats, bars))
        assertEquals("the bar", 4 * beats, vm.project.value.stepsPerBar)
        withSong(vm)
        idle()
        vm.bassToNotes(acid = true)
        assertEquals("the brick, in bars", bars, vm.project.value.let { p -> p.partSteps(p.song[0]) / p.stepsPerBar })
        waitUntil("the 303 never got the bass (${vm.sampleTask.value})") { vm.project.value.acid.steps.count { it.gate } > 0 }
        return vm.project.value.acid.length
    }

    private fun wholeBars(beats: Int, bars: Int) {
        val length = lineOf(beats, bars)
        assertEquals("steps left over after the last whole bar of a line of $length steps", 0, length % (4 * beats))
    }

    @Test
    fun inThreeBeatsTheBassOfALongBrickLoopsOnTheBar() = wholeBars(beats = 3, bars = 16)

    @Test
    fun control_inThreeBeatsTheBassOfAShortBrickLoopsOnTheBar() = wholeBars(beats = 3, bars = 8)

    @Test
    fun control_inFourBeatsTheBassOfALongBrickLoopsOnTheBar() = wholeBars(beats = 4, bars = 16)
}
