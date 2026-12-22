package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, rhythm: another scene chosen while the song's bass is put in notes. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePendantTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM whose first beat is at [firstBeat]: its bass plays the first beat of each bar. */
    private class Sink(val firstBeat: Double = 0.0) : CommandSink {
        /** The arpeggiator switched on or off, track by track, in order. */
        val arps = java.util.Collections.synchronizedList(ArrayList<Pair<Int, Boolean>>())
        @Volatile var step = -1
        /** Not null: the reading of the bass waits for it. */
        @Volatile var gate: java.util.concurrent.CountDownLatch? = null
        @Volatile var waiting = false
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
            gate?.let { waiting = true; it.await(30, java.util.concurrent.TimeUnit.SECONDS) }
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

    /** « Basse en notes » (on the 303: [acid]) asked in scene A, scene [then] chosen before the notes come. */
    private fun bassAsked(acid: Boolean, then: Int): Project {
        val sink = Sink()
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized(), sink)
        withSong(vm, 0.0)
        val gate = java.util.concurrent.CountDownLatch(1)
        sink.gate = gate
        vm.bassToNotes(acid)
        waitUntil({ "the bass is never read" }) { sink.waiting }
        vm.selectScene(then)
        pass(50)
        assertEquals("the scene shown", then, vm.project.value.scene)
        sink.gate = null
        gate.countDown()
        waitUntil({ "no notes: ${vm.sampleTask.value}" }) { vm.notice.value?.contains("notes") == true }
        return vm.project.value
    }

    private fun notesIn(p: Project, scene: Int) = p.switchScene(scene).tracks.sumOf { it.notes.notes.size }
    private fun acidIn(p: Project, scene: Int) = p.switchScene(scene).acid.steps.count { it != AcidStep() }

    @Test
    fun control_theBassFallsInTheSceneItWasAskedIn() {
        val p = bassAsked(acid = false, then = 0)
        assertTrue("A", notesIn(p, 0) > 0)
        assertEquals("B", 0, notesIn(p, 1))
    }

    @Test
    fun theBassFallsInTheSceneItWasAskedInEvenWhenAnotherIsShown() {
        val p = bassAsked(acid = false, then = 1)
        assertTrue("notes in A: ${notesIn(p, 0)}, in B: ${notesIn(p, 1)}", notesIn(p, 0) > 0 && notesIn(p, 1) == 0)
    }

    @Test
    fun control_theBassOnThe303FallsInTheSceneItWasAskedIn() {
        val p = bassAsked(acid = true, then = 0)
        assertTrue("A", acidIn(p, 0) > 0)
        assertEquals("B", 0, acidIn(p, 1))
    }

    @Test
    fun theBassOnThe303NeverReplacesAnotherScenesPattern() {
        val p = bassAsked(acid = true, then = 1)
        assertTrue("303 steps in A: ${acidIn(p, 0)}, in B: ${acidIn(p, 1)}", acidIn(p, 0) > 0 && acidIn(p, 1) == 0)
    }
}
