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

/** Lot C18T-88: the 303 step set is one of the line shown. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t88PasTest {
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

    /** What the engine holds of the 303: its root and each step, as last sent. */
    private class Line : CommandSink by Sink() {
        private val ACID_STEP = 12
        private val ACID_ROOT = 14
        private val STAGING = 39
        val steps = java.util.concurrent.ConcurrentHashMap<Int, Int>()
        /** The steps of the cell waiting for its launch line. */
        val waiting = java.util.concurrent.ConcurrentHashMap<Int, Int>()
        @Volatile private var staging = false
        @Volatile var root = -1
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == STAGING) staging = value > 0f
            if (type == ACID_STEP) (if (staging) waiting else steps)[a] = b
            if (type == ACID_ROOT) root = a
        }
    }

    /** « Générer » in part A while the song plays part B: B goes on with its own notes, the common root moved or not. */
    @Test
    fun thePartHeardKeepsItsNotesWhenAnotherIsGenerated() {
        val own = AcidPattern().copy(length = 16, steps = AcidPattern().steps.mapIndexed { i, s -> if (i % 4 == 0) AcidStep(gate = true, note = 7) else s }).sanitized()
        val line = Line()
        val vm = open(
            Project(acid = acid(1), harmony = Harmony(5, Scale.Minor), scenes = listOf(Scene("A", acid = acid(1)), Scene("B", acid = own)), scene = 0, song = listOf(SongPart(1, 4), SongPart(0, 4))).sanitized(),
            line,
        )
        vm._followSong.value = false
        vm.playSongPart(0)
        assertEquals("the part shown", 0, vm.project.value.scene)
        val before = own.root + 7
        vm.generateAcid()
        val now = vm.project.value.scenes[1].acid
        val sent = line.steps[0]
        vm.togglePlay()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS)
        assertTrue("the root has moved", now.root != own.root)
        assertEquals("the note of B, written", before, now.root + now.steps[0].note + 12 * now.steps[0].octave)
        assertEquals("the root the engine has", now.root, line.root)
        assertEquals("the first note of B in the engine", now.steps[0].pack(), sent)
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

    /** « Générer », « Annuler », « Rétablir » in part A: after each, B's first note as the engine has it ([sent]) is the written one. */
    private fun firstNoteOfB(line: Line, vm: RhythmViewModel, sent: Map<Int, Int>): List<String> {
        val roots = arrayListOf(vm.project.value.scenes[1].acid.root)
        val wrong = ArrayList<String>()
        fun look(after: String) {
            val b = vm.project.value.scenes[1].acid
            roots += b.root
            if (line.root != b.root || sent[0] != b.steps[0].pack()) wrong += after
        }
        vm.generateAcid()
        look("Générer")
        vm.undo()
        look("Annuler")
        vm.redo()
        look("Rétablir")
        vm.togglePlay()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS)
        assertTrue("control: the root moves each time: $roots", roots.zipWithNext().all { (a, b) -> a != b })
        return wrong
    }

    @Test
    fun the303OfAnotherPartPlayingInTheLiveKeepsItsNotes() {
        val line = Line()
        assertEquals("B sounds transposed after", emptyList<String>(), firstNoteOfB(line, live(line, launched = true), line.steps))
    }

    @Test
    fun the303OfAnotherPartWaitingInTheLiveKeepsItsNotes() {
        val line = Line()
        assertEquals("B starts transposed after", emptyList<String>(), firstNoteOfB(line, live(line, launched = false), line.waiting))
    }

    private fun end(vm: RhythmViewModel) {
        vm.togglePlay()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS)
    }

    /** The 303 taken out of the song while its cell waits: the line launched is the empty one. */
    @Test
    fun the303TakenOutIsNotLaunchedWithItsOldNotes() {
        val line = Line()
        val vm = live(line, launched = false)
        vm.removeAcidLine()
        val sent = line.waiting.toMap()
        val written = vm.project.value.scenes[1].acid.steps
        end(vm)
        assertEquals("the first step waiting", written[0].pack(), sent[0])
    }

    /** The cell of the part shown waits while « Annuler » moves the root: at its launch it is sent whole again, its curves with it. */
    @Test
    fun theWaitingCellOfThePartShownIsSentWholeAtItsLaunch() {
        val line = Line()
        val vm = live(line, launched = true)
        vm.generateAcid()
        vm.launchPad(LiveSlots.key(LiveSlots.ACID), 0)
        vm.undo()
        val waiting = line.waiting[0]
        val written = vm.project.value.acid.steps[0].pack()
        line.steps.clear()
        vm.liveLaunchedForTest(LiveSlots.ACID, 0, 16)
        val sent = line.steps[0]
        end(vm)
        assertEquals("the step waiting", written, waiting)
        assertEquals("sent again at the launch", written, sent)
    }

    /** The part the 303 plays in the Live is taken away by « Annuler »: its last notes go on, no empty line is sent. */
    @Test
    fun the303OfAPartTakenAwayGoesOn() {
        val line = Line()
        val vm = live(line, launched = true)
        vm.session.edit { p -> p.copy(scenes = p.scenes + p.scenes[1].copy(name = "C")) }
        vm.launchPad(LiveSlots.key(LiveSlots.ACID), 2)
        vm.liveLaunchedForTest(LiveSlots.ACID, 2, 16)
        assertEquals("control: the 303 of C", 2, vm._liveGrid.value!!.slot(LiveSlots.ACID).playing)
        line.steps.clear()
        vm.undo()
        val sent = line.steps.toMap()
        end(vm)
        assertEquals("control: C is gone", 2, vm.project.value.scenes.size)
        assertEquals("steps sent over the ones playing", emptyMap<Int, Int>(), sent)
    }

    /** A part chosen while a 303 cell waits takes its place in the engine: a new length sent then leaves that part's own line there. */
    @Test
    fun aPartChosenOverAWaitingCellKeepsItsOwnLine() {
        val line = Line()
        val vm = live(line, launched = false)
        val other = AcidPattern().copy(length = 16, steps = AcidPattern().steps.map { AcidStep(gate = true, note = 3) }).sanitized()
        vm.session.edit { p -> p.copy(scenes = p.scenes + p.scenes[1].copy(name = "C", acid = other)) }
        vm.selectScene(2)
        assertEquals("control: C waits", 2, vm._sessionUi.value.pending)
        val ofC = (0 until 16).associateWith { line.waiting[it] }
        assertEquals("control: C's own line", vm.project.value.scenes[2].acid.steps[0].pack(), ofC[0])
        vm.pushAcid(vm.project.value.acid)
        val after = (0 until 16).associateWith { line.waiting[it] }
        end(vm)
        assertEquals("the line waiting", ofC, after)
    }
}
