package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.kitName
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.remixEndBars
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/**
 * CHERCHE-18, zone « remix »: where a separated song comes in when it starts past its own first bars,
 * and where the notes followed from its voice fall when its first beat is not at 0 s.
 * Red on the frozen code; the controls (named « control ») are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixEntreeTest {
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

    /** C18-remix-76: the song skips its first 4 bars and comes in on the project's bar 5. */
    @Test
    fun aSongStartedFurtherInStillWaitsForItsPlace() {
        val vm = open(beat())
        withSong(vm)
        vm.setRemixStartBar(4)
        vm.setRemixAt(4 * 16)
        vm.playSongPart(0)
        val start = sink.stemStart[0L]!!
        vm.togglePlay()
        assertTrue("the song is heard on the first step, 4 bars before its place, from its frame $start", start < 0)
    }

    /** Control: the same place, the song from its own start: silence first, as wanted. */
    @Test
    fun controlASongFromItsStartWaitsForItsPlace() {
        val vm = open(beat())
        withSong(vm)
        vm.setRemixAt(4 * 16)
        vm.playSongPart(0)
        assertEquals(-4 * 96_000, sink.stemStart[0L])
        vm.togglePlay()
    }

    /** How far the first sung note is from a bar line of its new track, in ticks (a lead-in of the follower, one step long, is not it). */
    private fun ticksOffTheBar(firstBeat: Double): Int {
        sink.firstBeat = firstBeat
        val vm = open(beat())
        withSong(vm, firstBeat)
        val before = vm.project.value.tracks.map { it.id }
        vm.voiceToNotes()
        waitUntil("no voice track") { vm.project.value.tracks.any { it.id !in before && it.notes.notes.isNotEmpty() } }
        val notes = vm.project.value.tracks.first { it.id !in before }.notes.notes
        val bar = 16 * NoteClip.TICKS_PER_STEP
        return notes.filter { it.length > 2 * NoteClip.TICKS_PER_STEP }.minOf { it.start } % bar
    }

    /** C18-remix-77: every phrase starts on a bar of the song (first beat at 0.25 s): so must its first note. */
    @Test
    fun theVoiceInNotesKeepsTheSongsBars() {
        assertEquals("ticks off the bar (24 a sixteenth)", 0, ticksOffTheBar(0.25))
    }

    /** Control: the same phrases with the first beat at 0 s fall on the bar. */
    @Test
    fun controlWithItsFirstBeatAtZeroTheVoiceFallsOnTheBar() {
        assertEquals("ticks off the bar (24 a sixteenth)", 0, ticksOffTheBar(0.0))
    }
}
