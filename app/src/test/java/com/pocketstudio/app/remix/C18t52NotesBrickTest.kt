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
import com.pocketstudio.model.sceneView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.sin

/**
 * Lot C18T-52: the song's bass or voice asked in notes from one brick, another brick shown before
 * the notes are found. Red on the frozen code; the controls (the same brick shown all along) are green.
 */
@RunWith(RobolectricTestRunner::class)
class C18t52NotesBrickTest {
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

        /** A low note of 0.4 s on every beat. */
        fun bass(frame: Long): Float {
            val t = frame / 48_000.0
            return if (t % 0.5 < 0.4) (0.5 * sin(2 * Math.PI * 82.4 * t)).toFloat() else 0f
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

        /** Holds the reading of the song's stems until let go. */
        @Volatile var loadGate: CountDownLatch? = null
        override fun stemsLoad(paths: Array<String>): Long { loadGate?.await(30, TimeUnit.SECONDS); return 7L }
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += start to count
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else if (stem == 1) bass(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            val from = frames * k / buckets
            val to = frames * (k + 1) / buckets
            var peak = 0f
            var f = from
            while (f < to) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else if (stem == 1) bass(f) else 0.1f)); f += 24 }
            peak
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.loadGate?.countDown()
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

    private fun RhythmViewModel.finish() {
        waitUntil("the analysis never ended") { sampleTask.value !is SampleTask.Busy }
        assertEquals("notes were found", SampleTask.Idle, sampleTask.value)
        idle()
    }

    /** The 303's steps heard in brick [scene]. */
    private fun RhythmViewModel.acidOf(scene: Int): List<Any?> {
        val a = project.value.sceneView(scene).acid
        return listOf(a.length) + a.steps.map { it }
    }

    private fun start(): RhythmViewModel {
        val vm = open(beat())
        withSong(vm)
        // Both bricks have a 303 line of their own.
        vm.selectScene(1); idle()
        vm.session.edit { p ->
            p.copy(acid = p.acid.copy(steps = p.acid.steps.mapIndexed { i, st -> if (i % 8 == 3) st.copy(gate = true) else st }))
        }
        idle()
        vm.selectScene(0); idle()
        assertEquals(0, vm.project.value.scene)
        return vm
    }

    /** C18-remix-127 */
    @Test
    fun theBassOnThe303StaysInTheBrickItWasAskedFrom() {
        val vm = start()
        val a = vm.acidOf(0)
        val b = vm.acidOf(1)
        vm.bassToNotes(acid = true)
        assertTrue("the analysis runs", vm.sampleTask.value is SampleTask.Busy)
        vm.selectScene(1)
        vm.finish()
        assertEquals("the other brick's own 303 line", b, vm.acidOf(1))
        assertNotEquals("the brick I asked from got the bass", a, vm.acidOf(0))
    }

    @Test
    fun controlTheBassOnThe303FillsTheBrickShown() {
        val vm = start()
        val a = vm.acidOf(0)
        val b = vm.acidOf(1)
        vm.bassToNotes(acid = true)
        vm.finish()
        assertEquals("the other brick's own 303 line", b, vm.acidOf(1))
        assertNotEquals("the brick I asked from got the bass", a, vm.acidOf(0))
    }

    private fun voiceNotes(vm: RhythmViewModel, scene: Int): Int =
        vm.project.value.sceneView(scene).tracks.last().notes.notes.size

    /** C18-remix-127 */
    @Test
    fun theVoiceInNotesStaysInTheBrickItWasAskedFrom() {
        val vm = start()
        val tracks = vm.project.value.tracks.size
        vm.voiceToNotes()
        vm.selectScene(1)
        vm.finish()
        assertEquals("one track more", tracks + 1, vm.project.value.tracks.size)
        assertTrue("notes in A ${voiceNotes(vm, 0)}, in B ${voiceNotes(vm, 1)}", voiceNotes(vm, 0) > 0)
    }

    @Test
    fun controlTheVoiceInNotesFillsTheBrickShown() {
        val vm = start()
        vm.voiceToNotes()
        vm.finish()
        assertTrue("notes in A ${voiceNotes(vm, 0)}, in B ${voiceNotes(vm, 1)}", voiceNotes(vm, 0) > 0)
    }

    /** The brick is moved to another place during the analysis: the notes follow it. */
    @Test
    fun theVoiceInNotesFollowsTheBrickMovedMeanwhile() {
        val vm = start()
        vm.voiceToNotes()
        vm.moveScene(0, 1)
        vm.finish()
        assertTrue("notes in the brick moved ${voiceNotes(vm, 1)}, in the other ${voiceNotes(vm, 0)}", voiceNotes(vm, 1) > 0 && voiceNotes(vm, 0) == 0)
    }

    /** The other brick takes its place for good: nothing lands there, and it is said. */
    @Test
    fun theVoiceInNotesNeverLandsInTheBrickThatTookItsPlace() {
        val vm = start()
        val tracks = vm.project.value.tracks.size
        vm.voiceToNotes()
        vm.moveScene(1, 0, replace = true)
        waitUntil("the analysis never ended") { vm.sampleTask.value !is SampleTask.Busy }
        assertEquals("no track more", tracks, vm.project.value.tracks.size)
        assertEquals("Cette brique n'existe plus.", (vm.sampleTask.value as? SampleTask.Failed)?.message)
    }

    /** Asked while the song is still read, then the brick is moved: the notes follow it just the same. */
    @Test
    fun theVoiceInNotesFollowsTheBrickMovedWhileTheSongIsRead() {
        val gate = CountDownLatch(1)
        sink.loadGate = gate
        val vm = open(beat())
        vm.useSong(stemSet(0.0), null)
        vm.voiceToNotes()
        assertTrue("it waits for the song", vm.sampleTask.value is SampleTask.Busy)
        vm.moveScene(0, 1)
        gate.countDown()
        vm.finish()
        assertTrue("notes in the brick moved ${voiceNotes(vm, 1)}, in the other ${voiceNotes(vm, 0)}", voiceNotes(vm, 1) > 0 && voiceNotes(vm, 0) == 0)
    }
}
