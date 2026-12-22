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
 * CHERCHE-18, zone remix (red tests, nothing repaired): the song plays brick A, brick B comes next; the passage of
 * B's Remix cell is changed meanwhile (Live page). The part already sent ahead to the engine keeps the old setting.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixCaseSuivanteTest {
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

        /** The Remix cell waiting in the engine with the next part (-1: the whole song; null: none sent). */
        @Volatile var staged: Int? = null
        private var staging = false

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) return
            if (type == 39) staging = value > 0.5f  // CMD_STAGING
            if (type == 171 && staging) staged = a  // CMD_REMIX_CELL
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
        @Volatile var step = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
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

    /** A song A (8 bars) then B, « Voix », 2 bars, in B's Remix cell when [passage]; the screens on A. */
    private fun morceau(passage: Boolean): RhythmViewModel {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val vm = open(Project(tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0,
            song = listOf(SongPart(0, 8), SongPart(1, 8))).sanitized())
        withSong(vm)
        if (passage) put(vm)
        return vm
    }

    private fun put(vm: RhythmViewModel) {
        vm.liveRemix.choose(1, 3, 1, 2)
        waitUntil("the passage never came") { vm.project.value.remix.cell(1) != null && vm.liveRemix.busy.value == null }
    }

    /** The song plays its first part, the second one already waiting in the engine. */
    private fun play(vm: RhythmViewModel) {
        sink.staged = null
        vm.toggleSong()
        waitUntil("the next part never sent") { sink.staged != null }
        sink.step = 4
        assertEquals(0, vm.sessionUi.value.songIndex)
        assertEquals(1, vm.sessionUi.value.pending)
    }

    private fun end(vm: RhythmViewModel) {
        vm.stop()
        repeat(20) { idle() }
    }

    @Test
    fun givingTheSongBackToTheNextBrickIsHeardThere() {
        val vm = morceau(passage = true)
        play(vm)
        assertEquals("B waits with its passage", 1, sink.staged)
        vm.liveRemix.clear(1)
        repeat(40) { idle() }  // two seconds
        val staged = sink.staged
        end(vm)
        assertEquals("B still waits with the passage taken away", -1, staged)
    }

    @Test
    fun aPassagePutInTheNextBrickIsHeardThere() {
        val vm = morceau(passage = false)
        play(vm)
        assertEquals("B waits with the whole song", -1, sink.staged)
        put(vm)
        repeat(40) { idle() }
        val staged = sink.staged
        end(vm)
        assertEquals("B still waits with the whole song", 1, staged)
    }

    @Test
    fun control_theSameChangeBeforePlayIsHeard() {
        val vm = morceau(passage = true)
        vm.liveRemix.clear(1)
        play(vm)
        val staged = sink.staged
        end(vm)
        assertEquals(-1, staged)
    }
}
