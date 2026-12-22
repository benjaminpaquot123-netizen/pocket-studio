package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.ui.TimelineRoute
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

/** CHERCHE-18, zone « rythme »: a loop and a step remembered after what they pointed at is gone. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeResteTest {
    @get:Rule
    val compose = createComposeRule()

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

    private fun song() = Project().let { p ->
        val d = p.drums.toggle(0, 0)
        p.copy(drums = d, scenes = listOf(Scene("A", d), Scene("B", p.drums.toggle(1, 4))), scene = 0, song = listOf(SongPart(0, 2), SongPart(1, 2), SongPart(0, 2))).sanitized()
    }

    /** « Boucle » on a part that « Retirer » then takes away. */
    @Test
    fun theLoopGoesWithThePartItCovered() {
        val vm = open(song())
        vm.setSongLoop(2..2)
        vm.removeSongPart(2)
        assertNull("« Boucle » stays lit on a part that is gone", vm.songLoop.value)
    }

    @Test
    fun theLoopGoesWhenUndoTakesItsPartAway() {
        val vm = open(song())
        vm.duplicateSongPart(2)
        vm.setSongLoop(3..3)
        vm.undo()
        assertEquals(3, vm.project.value.song.size)
        assertNull("« Boucle » stays lit on a part that is gone", vm.songLoop.value)
    }

    /** ▶ of the timeline, really touched, with a loop on the last part; [remove]: that part is taken away first. The part that starts, null: nothing plays. */
    private fun started(remove: Boolean): Int? {
        val vm = open(song())
        vm.setSongLoop(2..2)
        if (remove) vm.removeSongPart(2)
        compose.setContent {
            PocketStudioTheme { TimelineRoute(vm, LocalLifecycleOwner.current, close = {}, openEditor = { _, _ -> }, openLane = {}) }
        }
        compose.onNodeWithTag("timeline_play").performClick()
        pass(1_000)
        val part = vm.sessionUi.value.songIndex.takeIf { vm.transport.value.playing }
        if (vm.transport.value.playing) vm.toggleSong()
        pass(200)
        return part
    }

    @Test
    fun playStartsTheSongOnceTheLoopedPartIsGone() {
        assertTrue("▶ does nothing", started(remove = true) != null)
    }

    @Test
    fun control_playStartsOnTheLoopedPart() {
        assertEquals(2, started(remove = false))
    }

    private fun acid(bars: Int) = AcidPattern().copy(length = bars * AcidPattern.STEPS_PER_PAGE).sanitized()

    /** The step in the 303's card, after the line shown became shorter by another way than « Longueur ». */
    @Test
    fun the303StepIsOnTheLineShownAfterAnotherPart() {
        val vm = open(Project(acid = acid(2), scenes = listOf(Scene("A", acid = acid(2)), Scene("B", acid = acid(1))), scene = 0).sanitized())
        vm.selectAcidStep(20)
        vm.selectScene(1)
        val line = vm.project.value.acid
        assertEquals("the line shown", 16, line.length)
        vm.editAcidStep { it.copy(gate = !it.gate, accent = !it.accent) }
        assertTrue("the card edits step ${vm.selectedAcidStep.value + 1} of ${line.length}", vm.project.value.acid.steps.take(16) != line.steps.take(16))
    }

    @Test
    fun the303StepIsOnTheLineShownAfterUndo() {
        val vm = open(Project(acid = acid(1)).sanitized())
        vm.setAcidBars(2)
        vm.selectAcidStep(20)
        vm.undo()
        assertEquals("the line shown", 16, vm.project.value.acid.length)
        assertTrue("the card shows step ${vm.selectedAcidStep.value + 1} of 16", vm.selectedAcidStep.value < 16)
    }

    @Test
    fun control_the303StepIsOnTheLineAfterLongueur() {
        val vm = open(Project(acid = acid(2)).sanitized())
        vm.selectAcidStep(20)
        vm.setAcidBars(1)
        assertEquals(0, vm.selectedAcidStep.value)
    }
}
