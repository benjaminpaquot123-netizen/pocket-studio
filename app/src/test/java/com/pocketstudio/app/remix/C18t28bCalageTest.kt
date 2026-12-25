package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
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

/**
 * Lot C18T-28B: the project's tempo moved while a separated song is there. C18-remix-57: the Remix cells of a song that
 * keeps its own tempo are made again. V1-012: a song put at the project's own tempo follows it when it moves.
 */
@RunWith(RobolectricTestRunner::class)
class C18t28bCalageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine stand-in holding a 20 s song; [cells] = the live Remix cells installed (index, sample). */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        val cells = ArrayList<Pair<Int, Long>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.RemixCell && target == 0L) cells += (index and 0xFF) to sample
        }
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
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        /** The copies asked for the song. */
        val ratios = java.util.Collections.synchronizedList(ArrayList<Double>())
        override fun stemsStretched(handle: Long, ratio: Double): Long { ratios += ratio; return 9_000L }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        @Synchronized fun installs(cell: Int) = cells.filter { it.first == cell && it.second != 0L }.size
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(times: Int) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            idle(1)
        }
    }

    private fun song(id: String, name: String): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, name, 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** Two bricks at 120 BPM and a separated song at 120 BPM too. */
    private fun open(): RhythmViewModel {
        val id = "c18-calage-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(2, 4)
        ProjectStore(File(app.filesDir, "projects"))
            .save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        vm.useSong(song("song-c18", "Ma chanson"))
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        return vm
    }

    /** The voice of bars 2 and 3 in brick B's Remix cell. */
    private fun RhythmViewModel.fillCell() {
        liveRemix.choose(1, 3, 1, 2)
        waitUntil("the passage cut") { project.value.remix.cell(1) != null && liveRemix.busy.value == null }
        waitUntil("the passage in the engine") { sink.installs(1) > 0 }
    }

    @Test
    fun aRemixCellIsFittedAgainWhenTheTempoMoves() {
        val vm = open()
        vm.setRemixFollowTempo(false)
        assertFalse("the song keeps its own tempo", vm.project.value.remix.followTempo)
        vm.fillCell()
        idle(20)
        val before = sink.installs(1)
        AppLog.clear()
        vm.setTempo(100.0)
        idle(100)
        assertTrue("the cell keeps the copy made at 120 BPM: slowed down, it plays lower", sink.installs(1) > before)
        // The fake engine never makes a stretched copy, the app writes down that it asked for the cell's (slot « r1 »).
        assertTrue("no copy of the cell was asked for at 100 BPM", AppLog.dump(200).contains("Case Remix : calage au tempo impossible (r1)"))
    }

    /** V1-012: put at the project's own tempo, nothing to fit; the tempo moved, the song is fitted to the new one. */
    @Test
    fun aSongPutAtTheProjectsTempoFollowsItWhenItMoves() {
        val vm = open()
        idle(20)
        assertEquals("nothing to fit at the same tempo", emptyList<Double>(), sink.ratios.toList())
        assertFalse("nothing is said to be fitted", vm.remixStretching.value)
        vm.setTempo(100.0)
        waitUntil("the song was fitted to 100 BPM") { sink.ratios.toList() == listOf(1.2) && !vm.remixStretching.value }
    }

    /** V1-012, control: « Caler au tempo » switched off on purpose stays off, whatever the tempo. */
    @Test
    fun controlSwitchedOffTheSongKeepsItsOwnTempo() {
        val vm = open()
        vm.setRemixFollowTempo(false)
        vm.setTempo(100.0)
        idle(40)
        assertEquals(emptyList<Double>(), sink.ratios.toList())
        assertFalse(vm.project.value.remix.followTempo)
    }

    /** C18-remix-125: the tempo goes out of reach while the song is being fitted: the screen no longer says it is. */
    @Test
    fun aTempoGoneTooFarDuringTheFittingIsNoLongerSaidToBeFitted() {
        val vm = open()
        vm.setRemixFollowTempo(true)
        vm.setTempo(100.0)
        assertTrue("the fitting is said", vm.remixStretching.value)
        vm.setTempo(250.0)
        idle(60)
        assertFalse("« Calage de la chanson au tempo… » never goes", vm.remixStretching.value)
    }
}
