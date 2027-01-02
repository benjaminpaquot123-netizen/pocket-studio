package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * REP-GEL, S-88-4: « J'annule ou je change la base au moment où une cellule 303 démarre : je n'entends pas l'ancienne
 * ligne, ni ses notes transposées. »
 */
@RunWith(RobolectricTestRunner::class)
class RepGelAcidTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM: a kick each half second, a bass holding one note for its first [bassSeconds]. */
    private class Sink(val bassSeconds: Double = 2.0) : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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
                when (stem) {
                    0 -> (t % 0.5).let { u -> (0.8 * sin(2 * PI * 55 * u) * exp(-14 * u)).toFloat() }
                    1 -> if (t < bassSeconds) (0.5 * sin(2 * PI * 55 * t)).toFloat() else 0f
                    else -> 0f
                }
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
        val id = "c18s-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun acid(bars: Int) = AcidPattern().copy(length = bars * AcidPattern.STEPS_PER_PAGE).sanitized()

    /** What the engine holds of the 303, and the launch it made that the app has not read yet. */
    private class Line : CommandSink by Sink() {
        val steps = java.util.concurrent.ConcurrentHashMap<Int, Int>()
        @Volatile private var staging = false
        @Volatile var root = -1
        /** The cell that starts now: what the engine's queue answers, once. */
        @Volatile var starts: IntArray? = null
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 39) staging = value > 0f
            if (type == 12 && !staging) steps[a] = b
            if (type == 14) root = a
        }
        override fun drainLaunchEvents(out: IntArray): Int {
            val s = starts ?: return 0
            starts = null
            s.copyInto(out)
            return 1
        }
    }

    /** The Live grid plays, part A shown: the 303 of part B is launched ([launched]) or waits for its line. */
    private fun live(line: Line, launched: Boolean): RhythmViewModel {
        val own = AcidPattern().copy(length = 16, steps = AcidPattern().steps.mapIndexed { i, s -> if (i % 4 == 0) AcidStep(gate = true, note = 7) else s }).sanitized()
        val drums = Project().drums.toggle(0, 0)
        val vm = open(
            Project(drums = drums, acid = acid(1), harmony = Harmony(5, Scale.Minor), scenes = listOf(Scene("A", drums, acid = acid(1)), Scene("B", drums, acid = own)), scene = 0).sanitized(),
            line,
        )
        vm.togglePlay()
        vm.launchPad(LiveSlots.key(LiveSlots.ACID), 1)
        if (launched) vm.liveLaunchedForTest(LiveSlots.ACID, 1, 0)
        val slot = vm._liveGrid.value!!.slot(LiveSlots.ACID)
        assertEquals("control: the 303 of B", if (launched) 1 to null else 0 to 1, slot.playing to slot.pending)
        assertEquals("control: the part shown", 0, vm.project.value.scene)
        return vm
    }

    private fun end(vm: RhythmViewModel) {
        vm.togglePlay()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS)
    }

    /** B's cell starts in the engine; the app has not looked at it when the base moves ([move]). */
    private fun startsThen(move: RhythmViewModel.() -> Unit) {
        val line = Line()
        val vm = live(line, launched = false)
        line.starts = intArrayOf(LiveSlots.ACID, 1, 0)
        line.steps.clear()
        vm.move()
        val b = vm.project.value.scenes[1].acid
        val sent = line.steps.toMap()
        val root = line.root
        end(vm)
        assertEquals("the base, one for every part", vm.project.value.acid.root, root)
        // Nothing sent over the line that starts, or its own notes again: never A's.
        if (sent.isNotEmpty()) assertEquals("the line sent over the one that starts", (0 until 16).map { b.steps[it].pack() }, (0 until 16).map { sent[it] })
    }

    @Test
    fun control_theBaseMovedAsACellStartsLeavesItsOwnLine() = startsThen { shiftAcidRoot(1) }

    @Test
    fun undoneAsACellStartsLeavesItsOwnLine() = startsThen { generateAcid(); undo() }

    /** The part the 303 plays is taken away: its last notes go on, at their own height; the next cell has the new base. */
    @Test
    fun theLastNotesOfAPartTakenAwayAreNotTransposed() {
        val line = Line()
        val vm = live(line, launched = true)
        vm.session.edit { p -> p.copy(scenes = p.scenes + p.scenes[1].copy(name = "C")) }
        vm.launchPad(LiveSlots.key(LiveSlots.ACID), 2)
        vm.liveLaunchedForTest(LiveSlots.ACID, 2, 16)
        vm.undo()
        assertEquals("control: C is gone", 2, vm.project.value.scenes.size)
        val before = line.root
        vm.shiftAcidRoot(1)
        pass(200)
        val kept = line.root
        vm.launchPad(LiveSlots.key(LiveSlots.ACID), 1)
        vm.liveLaunchedForTest(LiveSlots.ACID, 1, 32)
        pass(50)
        val next = line.root
        val written = vm.project.value.acid.root
        end(vm)
        assertEquals("the base under the last notes", before, kept)
        assertEquals("the base of the next cell", written, next)
    }
}
