package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.remix.StemRouting
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** CHERCHE-18, zone live: a remix cell's passage when the bar changes, and « Toute la chanson ici » while a passage is cut. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveRemixTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        /** Everything posted: (target, type, a, b, value). */
        val posts = ArrayList<List<Any>>()
        /** Remix cells installed: (target, index, sample). */
        val cells = ArrayList<Triple<Long, Int, Long>>()
        val created = HashMap<Long, Int>()
        val extracted = ArrayList<Triple<Int, Long, Long>>()
        @Volatile var rendered = false

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            posts += listOf(target, type, a, b, value)
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.RemixCell) cells += Triple(target, index, sample)
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = (next++).also { created[it] = data.size / channels }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 4800).toLong()
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            rendered = true
            return ExportResult.Cancelled
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += Triple(stem, start, count)
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) (0.5 * sin(2 * Math.PI * 220 * (start + i / 2) / 48_000.0)).toFloat() else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        /** The transport's step and where the engine marked the take's start. */
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark

        @Synchronized fun postsOf(target: (Long) -> Boolean): List<List<Any>> = posts.filter { target(it[0] as Long) }
        @Synchronized fun clear() = posts.clear()
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-d2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Boys", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    private fun open(id: String): RhythmViewModel {
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        return vm
    }

    private fun remixed(): RhythmViewModel {
        val id = "c18-remix-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        store.save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0).sanitized())
        val vm = open(id)
        vm.useSong(stemSet())
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        return vm
    }

    private fun cut(vm: RhythmViewModel, stem: Int) {
        vm.liveRemix.choose(1, stem, 1, 2)
        waitUntil("the passage cut") { vm.project.value.remix.cell(1)?.stem == stem && vm.liveRemix.busy.value == null }
    }

    /** How fast the engine reads brick B's passage: its sound's frames over its loop's (1: as recorded). */
    private fun speed(): Double {
        val live = sink.cells.last { it.first == 0L && it.third != 0L && (it.second and 0xFF) == 1 }
        return sink.created[live.third]!! / ((live.second ushr 12) * 6_000.0)
    }

    /** Four beats a bar, then three: the voice of the cell keeps its speed. */
    @Test
    fun aPassageKeepsItsSpeedWhenTheBarChanges() {
        val vm = remixed()
        cut(vm, 3)
        vm.setBeatsPerBar(3)
        repeat(40) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        vm.launchPad(SongPart.REMIX, 1)
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        assertEquals(1.0, speed(), 0.01)
    }

    /** Witness: the bar left alone. */
    @Test
    fun aPassagePlaysAtItsSpeed() {
        cut(remixed(), 3)
        assertEquals(1.0, speed(), 0.01)
    }

    /** « Toute la chanson ici » touched while another passage is being cut: the cell plays the whole song. */
    @Test
    fun theWholeSongAskedDuringACutStays() {
        val vm = remixed()
        cut(vm, 3)
        vm.liveRemix.choose(1, 1, 1, 2)
        assertNotNull("still cutting", vm.liveRemix.busy.value)
        vm.liveRemix.clear(1)
        assertNull(vm.project.value.remix.cell(1))
        waitUntil("the cut over") { vm.liveRemix.busy.value == null }
        assertNull("the cell plays the whole song", vm.project.value.remix.cell(1))
    }
}
