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
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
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

/** Lot P-39: which passage of the song a part plays once a brick's Remix cell is filled (S-n6-2, S-68-1, S-n6-3). */
@RunWith(RobolectricTestRunner::class)
class P39LiveRemixTest {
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

    /** Row B with brick A's passage, launched on purpose in a take. */
    private fun taken(): RhythmViewModel {
        val vm = remixed(listOf("Drop", "Drop 2"), SongPart(1, 4))
        vm.selectScene(1); vm.toggleHit(0, 0)
        vm.selectScene(0); vm.toggleHit(0, 0)
        vm.session.edit { q -> q.copy(song = emptyList()) }
        NativeEngine.sink = null  // the take on the test's own clock
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.launchRow(1)
        for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, 1, 16)
        vm.launchPad(SongPart.REMIX, 0)
        vm.liveLaunchedForTest(LiveSlots.REMIX, 0, 16)
        vm.takeClockForTest = 16; vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.takeClockForTest = 52; vm.tickPerformance()
        vm.togglePerformance()
        waitUntil("the take written: ${vm.take.value}") { vm.take.value is TakeUi.Done }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        NativeEngine.sink = sink
        assertEquals("control: brick A's passage over row B", listOf(1 to 0), vm.project.value.song.map { it.scene to it.sceneFor(SongPart.REMIX) }.distinct())
        return vm
    }

    /** S-n6-2: the passage of another brick, launched on purpose in the take, is not replaced by the new cell. */
    @Test
    fun thePassageLaunchedInTheTakeStaysUnderTheNewCell() {
        val vm = taken()
        put(vm, 1)
        assertEquals("the passage launched in the take", listOf(0), vm.project.value.song.map { it.sceneFor(SongPart.REMIX) }.distinct())
        vm.stop()
    }

    /** Its sound cut in the song meanwhile: still the passage launched. */
    @Test
    fun thePassageLaunchedInTheTakeStaysOnceItsPartIsEdited() {
        val vm = taken()
        vm.session.edit { q -> q.copy(song = q.song.map { it.copy(muted = it.muted + SongPart.DRUMS) }) }
        put(vm, 1)
        assertEquals("the passage launched in the take", listOf(0), vm.project.value.song.map { it.sceneFor(SongPart.REMIX) }.distinct())
        vm.stop()
    }

    /** A whole take of row [row] alone, played with its own passage, put after the song when [append]. */
    private fun plainTake(vm: RhythmViewModel, row: Int, append: Boolean) {
        NativeEngine.sink = null
        vm.setTakeAppend(append)
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.launchRow(row)
        for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, row, 16)
        vm.takeClockForTest = 16; vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))  // as on the phone: the screen sees the take run
        vm.takeClockForTest = 52; vm.tickPerformance()
        vm.togglePerformance()
        waitUntil("the take written: ${vm.take.value}") { vm.take.value is TakeUi.Done }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        NativeEngine.sink = sink
        vm.stop()
    }

    /** A new version undone, then a take put after the song: the choice made in the take the song holds is still known. */
    @Test
    fun thePassageLaunchedInTheTakeStaysOnceANewVersionIsUndone() {
        val vm = taken()
        vm.stop()
        val first = vm.project.value.liveTake
        plainTake(vm, 0, append = false)
        assertTrue("control: a new version", vm.project.value.liveTake != first)
        var undos = 0
        while (vm.project.value.liveTake != first && undos++ < 5) vm.undo()
        assertEquals("control: the first take is back", first, vm.project.value.liveTake)
        plainTake(vm, 0, append = true)
        assertTrue("control: put after the song", vm.project.value.song.any { it.scene == 1 } && vm.project.value.liveTake != first)
        put(vm, 1)
        assertEquals("the passage launched in the first take", listOf(0), vm.project.value.song.filter { it.scene == 1 }.map { it.sceneFor(SongPart.REMIX) }.distinct())
        vm.stop()
    }

    /** S-68-1: « Variation » of a part, a passage put in the variation's own cell: that one is heard in the part. */
    @Test
    fun aPassagePutInAVariationsCellIsHeardInItsPart() {
        val vm = remixed(listOf("Drop", "Drop 2"), SongPart(0, 4))
        vm.session.edit { q -> q.copy(song = listOf(SongPart(0, 4))).variationOfPart(0) }
        val scene = vm.project.value.song.single().scene
        assertTrue("control: a brick of its own", scene > 0)
        assertEquals("control: it still plays brick A's passage", 0, heard(vm))
        put(vm, scene)
        assertEquals(scene, heard(vm))
    }

    /** The same for a variation of a part of the take: it is a brick of its own, its new cell is heard. */
    @Test
    fun aPassagePutInTheVariationOfATakesPartIsHeard() {
        val vm = taken()
        vm.session.edit { q -> q.copy(song = q.song.take(1)).variationOfPart(0) }
        val scene = vm.project.value.song.single().scene
        assertTrue("control: a brick of its own", scene > 1)
        put(vm, scene)
        assertEquals(scene, heard(vm))
        vm.stop()
    }

    /** S-n6-3: saved with the old cell played by its variation: the cell changed is the one heard. */
    @Test
    fun aProjectKeptWithTheOldCellIsRepairedWhenTheCellChanges() {
        val vm = remixed(listOf("Drop", "Drop 2"), SongPart(1, 4))
        put(vm, 1)
        vm.session.edit { q -> q.copy(song = listOf(SongPart(1, 4, play = mapOf(SongPart.REMIX to 0)))) }
        assertEquals("control: as it was kept", 0, heard(vm))
        vm.liveRemix.choose(1, 0, 1, 2)
        waitUntil("the other passage") { vm.project.value.remix.cell(1)?.stem == 0 && vm.liveRemix.busy.value == null }
        assertEquals(1, heard(vm))
    }
}
