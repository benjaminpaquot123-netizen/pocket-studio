package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.withSongLengthenedForRemix
import com.pocketstudio.app.ui.remixRows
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
 * CHERCHE-18, zone remix (red tests, nothing repaired): a passage of the song in the Live's remix cell of a brick
 * that the project's song plays: the song itself makes way for it, and nothing says so.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixPassageDansMorceauTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz; the voice (stem 3) sings from 2 to 4.5 s, 8 to 11 s and 14 to 16 s. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        val phrases = listOf(2.0 to 4.5, 8.0 to 11.0, 14.0 to 16.0)
        /** (handle, start, count) of each read. */
        val extracted = ArrayList<Triple<Long, Long, Long>>()
        val loaded = ArrayList<Long>()
        val released = ArrayList<Long>()

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        /** The remix cell of the live engine (-1: the whole song); null while none was asked for. */
        @Volatile var cell: Int? = null

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 171 && target == 0L) cell = a  // CMD_REMIX_CELL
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

        @Synchronized override fun stemsLoad(paths: Array<String>): Long = (next++).also { loaded += it }
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += Triple(handle, start, count)
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        @Synchronized override fun stemsRelease(handle: Long): Boolean {
            released += handle
            return true
        }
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

    private fun stemSet(id: String = "song-b3"): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-passage-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel): StemSet {
        val set = stemSet()
        vm.useSong(set)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    private fun said(vm: RhythmViewModel): String {
        waitUntil("the board never finished") { vm.stemBoard.state.value.let { it.busy == null && it.message != null } }
        return vm.stemBoard.state.value.message!!
    }

    /** What each part of the song makes of the separated song: -1 the song itself, else a brick's passage. */
    private fun cells(p: Project): List<Int> = p.song.filter { it.plays(SongPart.REMIX) }.map { p.remixCellOf(it.sceneFor(SongPart.REMIX)) }

    /** An empty project whose song is the separated one, then its first bar of voice sent « Dans le Live ». */
    private fun sentToTheLive(): RhythmViewModel {
        val vm = open(Project().sanitized())
        val set = withSong(vm)
        assertEquals("the song made no part", listOf(-1), cells(vm.project.value))
        vm.stemBoard.send(StemSelection(set.id, 3, 96_000, 192_000), StemDestination.Live)
        said(vm)
        return vm
    }

    /** The song played (« Jouer le morceau »): the remix cell its first part gives the engine; stopped again. */
    private fun playedCell(vm: RhythmViewModel): Int? {
        sink.cell = null
        vm.toggleSong()
        waitUntil("the song never started") { sink.cell != null }
        val cell = sink.cell
        vm.stop()
        repeat(20) { idle() }
        return cell
    }

    @Test
    fun aPassageSentToTheLiveLeavesTheSongInTheMorceau() {
        val vm = sentToTheLive()
        assertEquals("the song's part plays a passage in a loop", listOf(-1), cells(vm.project.value))
    }

    @Test
    fun theSongIsStillWhatTheEnginePlaysAfterASendToTheLive() {
        val vm = sentToTheLive()
        val cell = playedCell(vm)
        assertEquals("the engine loops the passage in place of the song", -1, cell)
    }

    @Test
    fun control_theSongIsWhatTheEnginePlaysBeforeTheSend() {
        val vm = open(Project().sanitized())
        withSong(vm)
        val cell = playedCell(vm)
        assertEquals(-1, cell)
    }

    @Test
    fun control_theSamePassageOnALivePadLeavesTheSong() {
        val vm = open(Project().sanitized())
        val set = withSong(vm)
        vm.stemBoard.send(StemSelection(set.id, 3, 96_000, 192_000), StemDestination.LivePad(0))
        said(vm)
        assertTrue(vm.project.value.live.at(0) != null)
        assertEquals(listOf(-1), cells(vm.project.value))
    }

    /** Two parts of 4 bars (A, then B), a song of 60 s from the second bar at the project's tempo. */
    private fun twoParts(): Project = Project(
        tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0,
        song = listOf(SongPart(0, bars = 4), SongPart(1, bars = 4)),
        remix = Remix(setId = "s", name = "Ma chanson", songBpm = 120.0, seconds = 60.0, atStep = 16, placed = true),
    )

    private fun withPassage(p: Project) = p.copy(remix = p.remix.withCell(1, RemixCell(1, "voix.wav", "Voix", bars = 2, bpm = 120.0, stem = 3)))

    /** The four stems' lines of the Structure in part [part]: which ones show something. */
    private fun shownIn(p: Project, part: Int): List<Boolean> = (0 until Remix.STEMS).map { stem ->
        remixRows(p).first { it.key == Remix.stemKey(stem) }.spans!![part].isNotEmpty()
    }

    @Test
    fun theStructureShowsThePassageNotTheFourTracksOfTheSong() {
        val p = withPassage(twoParts())
        assertEquals(1, p.remixCellOf(p.song[1].sceneFor(SongPart.REMIX)))
        assertEquals("the drums, bass and other of the song are drawn where only the voice's passage is heard", false, shownIn(p, 1).take(3).any { it })
    }

    @Test
    fun control_theStructureShowsTheFourTracksWhereTheSongIsHeard() {
        assertEquals(List(4) { true }, shownIn(twoParts(), 1))
        assertEquals(List(4) { true }, shownIn(withPassage(twoParts()), 0))
    }

    @Test
    fun theMorceauMadeLongerPlaysTheEndOfTheSong() {
        val p = withPassage(twoParts())
        val longer = p.withSongLengthenedForRemix()
        assertTrue("no part added", longer.song.size > p.song.size)
        val added = longer.song.drop(p.song.size).map { longer.remixCellOf(it.sceneFor(SongPart.REMIX)) }
        assertEquals("the added parts loop the passage", added.map { -1 }, added)
    }

    @Test
    fun control_theMorceauMadeLongerWithoutAPassagePlaysTheEndOfTheSong() {
        val longer = twoParts().withSongLengthenedForRemix()
        assertTrue(longer.song.size > 2)
        assertTrue(longer.song.all { longer.remixCellOf(it.sceneFor(SongPart.REMIX)) == -1 })
    }
}
