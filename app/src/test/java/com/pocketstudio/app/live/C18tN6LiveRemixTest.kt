package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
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
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.liveStateOf
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.variationOfPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.sin

/** Lot C18T-N6: a Remix cell put on a brick is the one heard and lit in the song's part that plays this brick. */
@RunWith(RobolectricTestRunner::class)
class C18tN6LiveRemixTest {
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
        /** Set: the next reading of the song waits here until the test lets it go. */
        @Volatile var held: CountDownLatch? = null
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            held?.await(60, TimeUnit.SECONDS)
            return passage(stem, start, count)
        }
        @Synchronized private fun passage(stem: Int, start: Long, count: Long): FloatArray {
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

    private fun remixed(names: List<String>, part: SongPart, second: DrumPattern? = null): RhythmViewModel {
        val id = "c18-remix-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        store.save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums, label = names[0]), Scene("B", second ?: drums, label = names[1])), scene = 0, song = listOf(part)).sanitized())
        val vm = open(id)
        vm.useSong(stemSet())
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        put(vm, 0)
        // The part's passage comes from brick A (« Variation » keeps it so; a take may ask for it too).
        vm.session.edit { q -> q.copy(song = listOf(part.copy(play = mapOf(SongPart.REMIX to 0)))) }
        assertEquals("control: brick A's passage", 0, vm.project.value.song.single().sceneFor(SongPart.REMIX))
        return vm
    }

    private fun put(vm: RhythmViewModel, scene: Int) {
        vm.liveRemix.choose(scene, 3, 1, 2)
        waitUntil("the passage cut") { vm.project.value.remix.cell(scene) != null && vm.liveRemix.busy.value == null }
    }

    private fun heard(vm: RhythmViewModel) = vm.project.value.song.single().sceneFor(SongPart.REMIX)

    @Test
    fun theCellPutOnAVariationIsTheOnePlayed() {
        for (names in listOf(listOf("Drop", "Drop 2"), listOf("", ""))) {
            val vm = remixed(names, SongPart(1, 4))
            put(vm, 1)
            assertEquals("$names: the old cell still plays, the new one is lit", 1, heard(vm))
            val lit = vm.project.value.let { p -> p.liveStateOf(p.song.single(), 1, 0).slot(LiveSlots.REMIX).playing }
            assertEquals(1, lit)
            vm.undo()
            assertEquals("one undo step", 0, heard(vm))
            assertEquals(null, vm.project.value.remix.cell(1))
        }
    }

    /** Control: a take that launched brick A's passage over a brick of another kind keeps it. */
    @Test
    fun controlAPassageLaunchedInATakeStays() {
        val vm = remixed(listOf("Intro", "Drop"), SongPart(1, 4), DrumPattern(steps = 16).toggle(3, 6))
        put(vm, 1)
        assertEquals(0, heard(vm))
    }

    /** C18T-N12 (« Un projet enregistré avant la réparation profite aussi de la bonne écoute du morceau. ») replaces « moves nothing ». */
    @Test
    fun anotherPassageInTheSameCellIsTheOnePlayed() {
        val vm = remixed(listOf("Drop", "Drop 2"), SongPart(1, 4))
        put(vm, 1)
        vm.session.edit { q -> q.copy(song = listOf(SongPart(1, 4, play = mapOf(SongPart.REMIX to 0)))) }
        vm.liveRemix.choose(1, 0, 1, 2)
        waitUntil("the other passage") { vm.project.value.remix.cell(1)?.stem == 0 && vm.liveRemix.busy.value == null }
        assertEquals(1, heard(vm))
    }

    /** With C18T-69 the first part made its own keeps its name, the brick it came from is « Intro 2 »: the new cell is the one played. */
    @Test
    fun theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed() {
        val vm = remixed(listOf("Intro", "Drop"), SongPart(0, 4), DrumPattern(steps = 16).toggle(3, 6))
        vm.session.edit { q -> q.variationOfPart(0) }
        val made = vm.project.value.song.single().scene
        assertEquals("control: the names", listOf("Intro", "Intro 2"), listOf(made, 0).map { vm.project.value.sceneLabel(it) })
        assertEquals("control: brick A's passage", 0, heard(vm))
        put(vm, made)
        assertEquals("the old cell still plays, the new one is lit", made, heard(vm))
    }
}
