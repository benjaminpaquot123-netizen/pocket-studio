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
 * CHERCHE-18, zone « remix »: the song's voice or bass in notes, asked with a brick shown that plays after
 * the song's end. Red on the frozen code; the control (a brick the song plays in) is green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixNotesApresFinTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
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

    /** A separated song on the phone, as the separation leaves it. */
    private fun stemSet(firstBeat: Double): StemSet {
        val dir = StemStore.dirFor(app, "song-r2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true))
    }

    /** Intro (8 bars, the kick on pad 1 and the snare on pad 3), Drop (8 bars, the same beat). */
    private fun beat(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8).toggle(2, 4).toggle(2, 12)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Drop")), scene = 0,
            song = listOf(SongPart(0, repeats = 8), SongPart(1, repeats = 8)),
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

    /** Touches the button with brick [scene] shown; true when anything came of it (a track, or a word of failure). */
    private fun somethingHappens(scene: Int, touch: (RhythmViewModel) -> Unit): Boolean {
        // The song lasts 20 s: 10 bars at 120. Intro 12 bars, Drop 8 bars after it.
        val p = beat()
        val vm = open(p.copy(song = listOf(SongPart(0, repeats = 12), SongPart(1, repeats = 8))))
        withSong(vm)
        vm.selectScene(scene)
        idle()
        assertEquals("the brick shown", scene, vm.project.value.scene)
        assertEquals("the button starts free", SampleTask.Idle, vm.sampleTask.value)
        val before = vm.project.value
        val saidBefore = vm.notice.value
        var seen = false
        touch(vm)
        val until = System.currentTimeMillis() + 8_000
        while (!seen && System.currentTimeMillis() < until) {
            idle()
            Thread.sleep(5)
            seen = vm.project.value.tracks != before.tracks || vm.sampleTask.value is SampleTask.Failed || vm.notice.value != saidBefore
        }
        return seen
    }

    /** C18-remix-126 */
    @Test
    fun theVoiceInNotesAnswersFromABrickAfterTheSong() =
        assertTrue("the button did nothing and said nothing", somethingHappens(1) { it.voiceToNotes() })

    /** C18-remix-126 */
    @Test
    fun theBassInNotesAnswersFromABrickAfterTheSong() =
        assertTrue("the button did nothing and said nothing", somethingHappens(1) { it.bassToNotes() })

    /** Control: the brick the song plays in. */
    @Test
    fun controlTheVoiceInNotesAnswersFromABrickOfTheSong() =
        assertTrue("the button did nothing and said nothing", somethingHappens(0) { it.voiceToNotes() })

    /** Control: the bass, from the same brick. */
    @Test
    fun controlTheBassInNotesAnswersFromABrickOfTheSong() =
        assertTrue("the button did nothing and said nothing", somethingHappens(0) { it.bassToNotes() })
}
