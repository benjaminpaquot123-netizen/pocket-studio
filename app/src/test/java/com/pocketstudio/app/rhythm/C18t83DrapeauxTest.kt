package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneSteps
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

/** C18-rythme-317: a ▶ that waited for the song does what its button does once the song is loaded. */
@RunWith(RobolectricTestRunner::class)
class C18t83DrapeauxTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that plays nothing: the song's load and its fitting wait for a latch, the ends armed are kept. */
    private class Sink : CommandSink {
        private var next = 100L
        @Volatile var load: CountDownLatch? = null
        @Volatile var fit: CountDownLatch? = null
        @Volatile var held = false
        @Volatile var swaps = 0
        val ends = ArrayList<Int>()
        override fun sceneSwaps(): Int = swaps
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == ARM_SCENE_SWAP) synchronized(ends) { if (a >= 0 && b == 2) ends += a else ends.clear() }
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4_800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long {
            load?.await(30, TimeUnit.SECONDS)
            return synchronized(this) { next++ }
        }
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long {
            fit?.let { held = true; it.await(30, TimeUnit.SECONDS) }
            return synchronized(this) { next++ }
        }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L

        companion object { const val ARM_SCENE_SWAP = 40 }
    }

    private val sink = Sink()
    private val opened = ArrayList<RhythmViewModel>()

    @After
    fun end() {
        sink.load?.countDown()
        sink.fit?.countDown()
        opened.forEach { if (it.transport.value.playing) it.togglePlay() }
        repeat(5) { pass(50) }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18f-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized().copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        return RhythmViewModel(app).also { vm ->
            opened += vm
            waitUntil("the project never opened") { vm.project.value.name == id }
        }
    }

    private fun beat() = DrumPattern(steps = 16).toggle(0, 0)

    // « ⟳ Partie » gone on by itself, the app closed while the music plays.

    // A separated song: its load, its fitting.

    private fun useSong(vm: RhythmViewModel) {
        val dir = StemStore.dirFor(app, "c18-flags")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
    }

    /** A project whose song is still loading ([held]) or loaded, [edit] made; what the test does, then the load ends. */
    private fun loading(held: Boolean, edit: (Project) -> Project, after: (Project) -> Project = { it }, gestures: (RhythmViewModel) -> Unit): RhythmViewModel {
        val vm = open(Project(tempoBpm = 120.0, drums = beat()))
        vm.session.edit { edit(it) }
        if (held) sink.load = CountDownLatch(1)
        useSong(vm)
        vm.session.edit { after(it) }
        waitUntil("the load never started") { vm.remixLoading.value || !held }
        if (!held) waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        vm.playStartsForTest = mutableListOf()
        gestures(vm)
        repeat(5) { pass(20) }
        sink.load?.countDown()
        waitUntil("the load never ends") { !vm.remixLoading.value && vm.stemOverview.value != null }
        repeat(10) { pass(50) }
        return vm
    }

    private fun longPart(p: Project) = p.copy(song = listOf(SongPart(0, bars = 2 * (p.sceneSteps(0) / p.stepsPerBar).coerceAtLeast(1))))

    @Test
    fun control_aLongPartPlaysWholeOnceTheSongIsLoaded() = assertEquals(listOf("part 0 row 0"), loading(false, ::longPart) { it.togglePart() }.playStartsForTest)

    @Test
    fun aLongPartPlaysWholeEvenWhenItWaitedForTheSong() = assertEquals(listOf("part 0 row 0"), loading(true, ::longPart) { it.togglePart() }.playStartsForTest)

    private fun endsOnce(held: Boolean): Boolean {
        val vm = loading(held, { it.copy(songLoops = false) }, { it.copy(song = emptyList()) }) { it.toggleWholeSong() }
        assertTrue("it plays", vm.transport.value.playing)
        assertTrue("no structure: ${vm.project.value.song}", vm.project.value.song.isEmpty())
        return synchronized(sink.ends) { sink.ends.isNotEmpty() }
    }

    @Test
    fun control_aSongWithoutStructureSetToStopEndsAfterOnePass() = assertTrue(endsOnce(false))

    @Test
    fun aSongWithoutStructureSetToStopEndsAfterOnePassEvenWhenItWaited() = assertTrue("no end armed: it loops for ever", endsOnce(true))

    @Test
    fun control_aPlayThatWaitsStartsOnceTheSongIsLoaded() = assertTrue(loading(true, { it }) { it.togglePlay() }.transport.value.playing)

    // « À la fin » changed during the single pass.
}
