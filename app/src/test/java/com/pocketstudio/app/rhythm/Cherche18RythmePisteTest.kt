package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.midi.KnobTarget
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: a song's bass in notes, a frozen track emptied, a take done again, the arpeggiator. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePisteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM whose first beat is at [firstBeat]: its bass plays the first beat of each bar. */
    private class Sink(val firstBeat: Double = 0.0) : CommandSink {
        /** The arpeggiator switched on or off, track by track, in order. */
        val arps = java.util.Collections.synchronizedList(ArrayList<Pair<Int, Boolean>>())
        @Volatile var step = -1
        override fun currentStep(): Int = step
        override fun playPosition(): Double = step.toDouble()
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == EXPRESSION && (a and 0xffff) == NativeEngine.EXPR_ARP_ON) arps += (a shr 16) to (value > 0.5f)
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
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                val u = (t - firstBeat) % 2.0
                if (stem == 1 && t >= firstBeat && u < 0.5) (0.5 * sin(2 * PI * 55 * u)).toFloat() else 0f
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel, firstBeat: Double) {
        val dir = StemStore.dirFor(app, "c18-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    private companion object {
        /** NativeEngine's CMD_EXPRESSION. */
        const val EXPRESSION = 60
    }

    private fun bassStarts(firstBeat: Double): List<Int> {
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).sanitized(), Sink(firstBeat))
        withSong(vm, firstBeat)
        assertEquals("the song's first beat", firstBeat, vm.project.value.remix.firstBeat, 1e-6)
        val before = vm.project.value.tracks.map { it.id }
        vm.bassToNotes(false)
        waitUntil({ "no notes: ${vm.sampleTask.value}" }) { vm.project.value.tracks.any { it.id !in before } }
        val notes = vm.project.value.tracks.first { it.id !in before }.notes.notes
        assertTrue("no notes", notes.isNotEmpty())
        return notes.map { Math.round(it.start / NoteClip.TICKS_PER_STEP.toDouble()).toInt() % 16 }.distinct()
    }

    /** The song's bass plays the first beat of each bar; the song starts with half a second of silence. */
    @Test
    fun theBassInNotesFallsOnTheSongsBeats() = assertEquals(listOf(0), bassStarts(firstBeat = 0.5))

    @Test
    fun control_theBassOfASongStartingAtOnceFallsOnItsBeats() = assertEquals(listOf(0), bassStarts(firstBeat = 0.0))

    private fun emptied(frozen: Boolean): RhythmViewModel {
        val notes = NoteClip(notes = listOf(Note(0, 24, 60)))
        val p = Project(scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).copy(synthNotes = notes).sanitized()
        val vm = open(if (frozen) Freeze.frozen(p, 0, "gel.wav", 2.0, "gel")!! else p)
        assertEquals(1, vm.project.value.track(0).notes.notes.size)
        vm.clearTrackNotes(0)
        pass(100)
        return vm
    }

    /** « Vider dans la partie A » on a frozen track: refused with a word, as the piano roll does. */
    @Test
    fun aFrozenTrackIsNotEmptiedInSilence() {
        val vm = emptied(frozen = true)
        assertTrue("frozen", Freeze.isFrozen(vm.project.value, 0))
        assertTrue("${vm.project.value.track(0).notes.notes.size} note(s), « ${vm.notice.value} »", vm.project.value.track(0).notes.notes.size == 1 || vm.notice.value?.contains("elée") == true)
    }

    @Test
    fun control_aTrackIsEmptied() = assertEquals(0, emptied(frozen = false).project.value.track(0).notes.notes.size)

    /** A 303 take with a knob moved, then a curve of another setting drawn; « Refaire ». */
    @Test
    fun aCurveDrawnAfterATakeSurvivesRefaire() {
        val sink = Sink()
        val vm = open(Project(), sink)
        val cutoff = AutoTarget.acid(0)
        sink.step = 0
        vm.recordTake(TakeSource.ACID)
        sink.step = 1
        rhythmKnobHost(vm).apply(KnobTarget(cutoff), 0.2f)
        sink.step = 9
        rhythmKnobHost(vm).apply(KnobTarget(cutoff), 0.9f)
        vm.recordTake(TakeSource.ACID)
        assertTrue("the take wrote its curve", vm.project.value.automation.any { it.target == cutoff })
        val pan = AutoTarget(AutoTarget.PAN)
        vm.addAutomation(pan)
        vm.setAutomationPoint(vm.project.value.automation.indexOfFirst { it.target == pan }, 0, 0.3f)
        assertTrue(vm.project.value.automation.any { it.target == pan })
        vm.redoTake()
        assertFalse("the take's curve went", vm.project.value.automation.any { it.target == cutoff })
        assertTrue("the curve drawn since went with it", vm.project.value.automation.any { it.target == pan })
        vm.stop()
        pass(500)
    }

    private fun arpOf(leave: (RhythmViewModel) -> Unit): Pair<Boolean, Boolean?> {
        val sink = Sink()
        val vm = open(Project(), sink)
        vm.addTrack()
        assertTrue(vm.selectedTrack.value != 0)
        vm.setArp(ArpUi(on = true))
        sink.arps.clear()
        leave(vm)
        pass(200)
        assertEquals("the first track is shown", 0, vm.selectedTrack.value)
        return vm.play.value.arp.on to sink.arps.lastOrNull { it.first == 0 }?.second
    }

    /** The track played goes with « Annuler »: the arpeggiator shown on plays on the first track. */
    @Test
    fun theArpeggiatorShownOnPlaysAfterTheTrackIsUndone() {
        val (shown, plays) = arpOf { vm ->
            var n = 0
            while (vm.project.value.tracks.isNotEmpty() && n++ < 6) { vm.undo(); pass(50) }
        }
        assertEquals("shown $shown", shown, plays == true)
    }

    @Test
    fun control_theArpeggiatorFollowsTheTrackChosen() {
        val (shown, plays) = arpOf { it.selectTrack(0) }
        assertTrue(shown)
        assertEquals(true, plays)
    }
}
