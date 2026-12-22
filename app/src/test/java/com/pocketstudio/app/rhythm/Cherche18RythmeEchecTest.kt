package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.remix.tempoLine
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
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
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * C18-rythme, a song that fails once: the one chosen meanwhile, and the second try.
 * Red on purpose: each test says what the user should get. The `control_` tests are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeEchecTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        val release = CountDownLatch(1)
        /** The first song cannot be read. */
        @Volatile var firstLoadFails = false
        /** How many fittings fail before one works. */
        @Volatile var fitsToFail = 0
        val loads: MutableList<String> = Collections.synchronizedList(mutableListOf())
        val fits = java.util.concurrent.atomic.AtomicInteger()
        /** What reached the engine, in order: « stems » (a song installed), « play », « stop ». */
        val events: MutableList<String> = Collections.synchronizedList(mutableListOf())
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 5) events += if (value > 0.5f) "play" else "stop"
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.Stems && sample != 0L) events += "stems"
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long {
            // The song takes its time to load (5 s on the phone): it ends when the test says.
            loads += File(paths.first()).parentFile!!.name
            release.await(60, TimeUnit.SECONDS)
            if (firstLoadFails && loads.size == 1) return 0L
            return synchronized(this) { next++ }
        }
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = if (fits.incrementAndGet() <= fitsToFail) 0L else 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()
    private var vm: RhythmViewModel? = null

    @After
    fun tearDown() {
        sink.release.countDown()
        // Stopped before the fake engine goes (the watchers of a playing transport would read the real one).
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        repeat(5) { idle() }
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

    private fun stemSet(key: String): StemSet {
        val dir = StemStore.dirFor(app, key)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Chanson $key", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    private fun open(bpm: Double): RhythmViewModel {
        val id = "c18-fail-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = bpm, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { this.vm = it }
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** Song A put in the project, then song B while A loads, and ▶; [failing]: A cannot be read. */
    private fun secondSongDuringTheLoad(failing: Boolean): RhythmViewModel {
        sink.firstLoadFails = failing
        val vm = open(120.0)
        val b = stemSet("c18-b")
        vm.useSong(stemSet("c18-a"))
        waitUntil("the first load never started") { sink.loads.size == 1 }
        vm.useSong(b)
        repeat(5) { idle() }
        assertEquals(b.id, vm.project.value.remix.setId)
        vm.togglePlay()
        repeat(5) { idle() }
        sink.release.countDown()
        // Long enough for a second load, should there be one.
        repeat(100) { idle(); Thread.sleep(5) }
        return vm
    }

    @Test
    fun theSongChosenWhileAnotherFailsToLoadIsLoaded() {
        secondSongDuringTheLoad(failing = true)
        assertEquals("the songs read", listOf("c18-a", "c18-b"), sink.loads.toList())
    }

    @Test
    fun aWaitingPlayStartsEvenWhenTheFirstSongFailed() {
        val vm = secondSongDuringTheLoad(failing = true)
        assertTrue("▶ never starts, the message stays: ${vm.notice.value}", vm.transport.value.playing)
    }

    @Test
    fun control_theSongChosenWhileAnotherLoadsIsLoadedAndPlays() {
        val vm = secondSongDuringTheLoad(failing = false)
        assertEquals(listOf("c18-a", "c18-b"), sink.loads.toList())
        assertTrue(vm.transport.value.playing)
    }

    /** ▶ pressed while the song loads, then the song taken away: ▶ waits for nothing any more. */
    @Test
    fun aWaitingPlayStartsWhenTheSongIsTakenAwayDuringItsLoad() {
        val vm = open(120.0)
        vm.useSong(stemSet("c18-a"))
        waitUntil("the load never started") { sink.loads.size == 1 }
        vm.togglePlay()
        repeat(5) { idle() }
        vm.clearRemix()
        repeat(5) { idle() }
        sink.release.countDown()
        repeat(100) { idle(); Thread.sleep(5) }
        assertFalse("still loading", vm.remixLoading.value)
        assertTrue("▶ never starts and the message stays: ${vm.notice.value}", vm.transport.value.playing || vm.notice.value?.contains("harge") != true)
    }

    /** The song in a project at [bpm], « Caler au tempo » on, settled. */
    private fun fitted(bpm: Double): RhythmViewModel {
        sink.release.countDown()
        val vm = open(bpm)
        vm.useSong(stemSet("c18-fit"))
        waitUntil("never loaded") { !vm.remixLoading.value && "stems" in sink.events }
        vm.setRemixFollowTempo(true)
        repeat(40) { idle(); Thread.sleep(5) }
        return vm
    }

    private fun offThenOn(vm: RhythmViewModel) {
        vm.setRemixFollowTempo(false)
        repeat(40) { idle(); Thread.sleep(5) }
        vm.setRemixFollowTempo(true)
        repeat(40) { idle(); Thread.sleep(5) }
    }

    /** Memory was short, then freed: « Caler au tempo » off and on tries again. */
    @Test
    fun switchingTheTempoFitOffAndOnTriesAgain() {
        sink.fitsToFail = 1
        val vm = fitted(90.0)
        assertEquals("the first try", 1, sink.fits.get())
        assertTrue("the failure is said: ${vm.notice.value}", vm.notice.value?.contains("mémoire insuffisante") == true)
        offThenOn(vm)
        assertEquals("no second try", 2, sink.fits.get())
    }

    @Test
    fun control_aFitThatWorksIsMadeAgainAfterOffAndOn() {
        val vm = fitted(90.0)
        assertEquals(1, sink.fits.get())
        offThenOn(vm)
        assertEquals(2, sink.fits.get())
    }

    /** Song at 85, project at 174: nothing is fitted, so the line under the song does not say it is. */
    @Test
    fun aSongTooFarFromTheTempoIsNotSaidToFollowIt() {
        val line = tempoLine(true, 85.0, 174.0)
        assertFalse(line, line.contains("se cale sur le tempo"))
    }

    @Test
    fun control_aSongWithinReachIsSaidToFollow() = assertTrue(tempoLine(true, 120.0, 174.0).contains("se cale sur le tempo"))
}
