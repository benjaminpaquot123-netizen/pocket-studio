package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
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

/** Lot C18T-88: the slicer's cuts, a fitted pad's own tempo, a live loop in the song's meter. */
@RunWith(RobolectricTestRunner::class)
class C18t88PadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Stands in for the engine: sounds get a handle, nothing is played. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private lateinit var id: String

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun tone(seconds: Float = 1f) =
        Pcm(FloatArray((48_000 * seconds).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    /** Opens [p] with the sounds [files] on disk. */
    private fun open(p: Project = Project(name = MARK), vararg files: String, seconds: Float = 1f): RhythmViewModel {
        id = "c18-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        val named = p.copy(name = MARK)
        store.save(id, named)
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), tone(seconds))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    /** « Découper », then « Grille » before the attacks are found: « Sur les pads » must come back. */
    @Test
    fun theGridChosenWhileTheAttacksAreLookedForCanBeApplied() {
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, PadSample("loop.wav", "Boucle"))) }, "loop.wav")
        vm.selectPad(0)
        vm.openSlicer()
        assertTrue(vm.slicer.value!!.busy)
        vm.setSliceMode(SliceMode.Grid)
        repeat(100) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        assertFalse("« Sur les pads » stays grey for good", vm.slicer.value!!.busy)
    }

    /** A loop of 4 beats fitted to a 120 song, kept in the library: its own tempo is said (90), not the song's. */
    @Test
    fun aFittedPadKeptInTheLibraryKeepsItsOwnTempo() {
        val vm = open()
        vm.selectPad(0)
        val loop = tone(4 * 60f / 90f)
        vm.placeOnPad(loop, "Boucle")
        waitUntil("the loop never landed") { vm.project.value.drums.lanes[0].sample != null && vm.sampleTask.value !is SampleTask.Busy }
        vm.session.edit { p -> p.copy(tempoBpm = 120.0, drums = p.drums.withSample(0, p.drums.lanes[0].sample!!.copy(start = 0f, end = 1f, fitBeats = 4))) }
        val before = MySoundLibrary.sounds.value.map { it.id }.toSet()
        assertTrue(vm.keepPadInLibrary(0))
        waitUntil("never kept: ${vm.notice.value}") { MySoundLibrary.sounds.value.any { it.id !in before } }
        assertEquals("tempo kept", 90.0, MySoundLibrary.sounds.value.first { it.id !in before }.bpm, 1.0)
    }

    /** S14: a cut placed by hand stays when the sensitivity moves. */
    @Test
    fun aCutPlacedByHandStaysWhenTheSensitivityMoves() {
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, PadSample("loop.wav", "Boucle"))) }, "loop.wav")
        vm.selectPad(0)
        vm.openSlicer()
        waitUntil("the attacks never came") { !vm.slicer.value!!.busy }
        vm.toggleSliceMarker(0.4f)
        assertTrue("control: ${vm.slicer.value!!.markers}", 0.4f in vm.slicer.value!!.markers)
        vm.setSliceSensitivity(0.8f)
        waitUntil("the attacks never came back") { !vm.slicer.value!!.busy }
        assertTrue("the cut placed by hand is gone: ${vm.slicer.value!!.markers}", 0.4f in vm.slicer.value!!.markers)
    }

    /** Beats of the live loop made from a drum pad's sound of one bar, then from the library, at 120 BPM. */
    private fun liveBeats(beatsPerBar: Int): List<Int> {
        val seconds = beatsPerBar * 0.5f
        val vm = open(Project(tempoBpm = 120.0, beatsPerBar = beatsPerBar).let { it.copy(drums = it.drums.withSample(0, PadSample("loop.wav", "Boucle"))) }, "loop.wav", seconds = seconds)
        vm.liveFromDrumPad(3, 0)
        vm.placeOnLivePad(2, tone(seconds), "Boucle", 120.0, false)
        waitUntil("the loop never landed") { vm.project.value.live.at(2) != null }
        return listOf(vm.project.value.live.at(3)!!.beats, vm.project.value.live.at(2)!!.beats)
    }

    @Test
    fun aBarOfThreeFourLoopsOnThreeBeats() = assertEquals(listOf(3, 3), liveBeats(3))

    @Test
    fun aBarOfFiveFourLoopsOnFiveBeats() = assertEquals(listOf(5, 5), liveBeats(5))

    @Test
    fun control_aBarOfFourFourLoopsOnFourBeats() = assertEquals(listOf(4, 4), liveBeats(4))

    private companion object {
        const val MARK = "c18t88"
    }

    /** On the last pad only one slice has a pad: the cuts put by hand stay on the wave all the same. */
    @Test
    fun theCutsPlacedByHandStayOnTheLastPadToo() =
        assertEquals(listOf(0f, 0.3f, 0.6f), Slicer.withPlaced(listOf(0f), listOf(0.3f, 0.6f), 1))

    /** With cuts put by hand, the attacks that give way are the weakest ones, not the last ones of the sound. */
    @Test
    fun theStrongestAttacksStayBesideTheCutsPlacedByHand() {
        // Time to strength; as the engine's detector: the start, then the strongest ones in time order.
        val attacks = listOf(0.1f to 1, 0.2f to 2, 0.5f to 3, 0.7f to 5, 0.9f to 4)
        fun found(max: Int) = listOf(0f) + attacks.sortedByDescending { it.second }.take(max - 1).map { it.first }.sorted()
        fun cuts(placed: List<Float>) = Slicer.withPlaced(Slicer.attacksBeside(placed, 4, ::found), placed, 4)
        assertEquals(listOf(0f, 0.3f, 0.7f, 0.9f), cuts(listOf(0.3f)))
        // An attack right on a cut by hand is that cut: another takes its place.
        assertEquals(listOf(0f, 0.5f, 0.7f, 0.9f), cuts(listOf(0.7f)))
        assertEquals("control: none by hand", listOf(0f, 0.5f, 0.7f, 0.9f), cuts(emptyList()))
    }

    /** A long sound is not searched over and over: ten attacks, seven cuts by hand, sixteen pads take two searches. */
    @Test
    fun theAttacksAreNotSearchedOverAndOver() {
        var searches = 0
        val found = Slicer.attacksBeside(List(7) { 0.05f + it * 0.1f }, 16) { max -> searches++; List(minOf(max, 10)) { it * 0.1f } }
        assertEquals("attacks kept", 9, found.size)
        assertEquals("searches", 2, searches)
    }
}
