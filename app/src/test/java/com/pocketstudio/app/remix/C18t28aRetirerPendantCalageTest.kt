package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lot C18T-28A, C18-remix-141: the song taken off, or let go, while it is being fitted to the tempo (seconds of work
 * on a phone). The screen never waits for the fitting; the song is freed once, when the fitting is over.
 */
@RunWith(RobolectricTestRunner::class)
class C18t28aRetirerPendantCalageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        /** The songs freed, in order. */
        private val released = ArrayList<Long>()
        @Synchronized fun releasedNow(): List<Long> = released.toList()
        /** What the fitting to the tempo waits for (seconds of work on a phone), and whether it has begun. */
        var stretchGate: CountDownLatch? = null
        val stretching = CountDownLatch(1)
        /** Fittings running now, and the most there ever were at once (each holds a whole song in memory). */
        private val running = AtomicInteger()
        val mostAtOnce = AtomicInteger()

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFromPcm(data: FloatArray): Long = 9L
        override fun stemsFrames(handle: Long): Long = 48_000L * 60
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(count.toInt() * 2) { 0.2f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.2f }
        override fun stemsStretched(handle: Long, ratio: Double): Long {
            val now = running.incrementAndGet()
            mostAtOnce.updateAndGet { maxOf(it, now) }
            stretching.countDown()
            stretchGate?.await(30, TimeUnit.SECONDS)
            running.decrementAndGet()
            return 8L
        }
        @Synchronized override fun stemsRelease(handle: Long): Boolean {
            released += handle
            return true
        }
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.stretchGate?.countDown()
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    /** A separated song on the phone, as the separation leaves it. */
    private fun song(id: String, bpm: Double = 120.0): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, id, 60.0, SongInfo(bpm = bpm, firstBeat = 0.0, root = 9, minor = true))
    }

    /** A project of its own (a kick), at [bpm]: a song put in it follows its tempo. */
    private fun open(bpm: Double = 120.0): RhythmViewModel {
        val drums = DrumPattern().toggle(0, 0)
        val id = "c18t28a-${System.nanoTime()}"
        store.save(id, Project(name = id, tempoBpm = bpm, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0, song = listOf(SongPart(0, bars = 4))).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    // --- « Retirer du morceau » while the song is being fitted to the tempo ------------------------

    /** How long the screen is held by « Retirer du morceau », the fitting (3 s here) running or not. */
    private fun removeHolds(fitting: Boolean): Long {
        if (fitting) sink.stretchGate = CountDownLatch(1)
        val vm = open(bpm = if (fitting) 100.0 else 120.0)
        vm.useSong(song("chanson"))
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        if (fitting) {
            waitUntil("the fitting never began") { sink.stretching.count == 0L }
            assertTrue("the screen does not say it", vm.remixStretching.value)
            Thread { Thread.sleep(3000); sink.stretchGate!!.countDown() }.start()
        }
        val t0 = System.nanoTime()
        vm.clearRemix()
        val held = (System.nanoTime() - t0) / 1_000_000
        assertEquals("the song is still there", null, vm.project.value.remix.setId)
        return held
    }

    @Test
    fun takingTheSongOffWhileItIsFittedDoesNotFreezeTheScreen() {
        val held = removeHolds(fitting = true)
        assertTrue("the screen was frozen for $held ms", held < 500)
    }

    @Test
    fun takingTheSongOffOnceItPlaysIsImmediate() {
        val held = removeHolds(fitting = false)
        assertTrue("the screen was frozen for $held ms", held < 500)
    }

    // --- The song itself: let go while a copy of it is being made ------------------------------------

    @Test
    fun aSongLetGoWhileItIsFittedIsFreedOnceTheFittingIsOver() {
        sink.stretchGate = CountDownLatch(1)
        NativeEngine.sink = sink
        val song = NativeStems.load("d", "b", "o", "v")!!
        var copy: NativeStems? = null
        val fitting = Thread { copy = song.stretched(1.2) }.apply { start() }
        assertTrue("the fitting never began", sink.stretching.await(10, TimeUnit.SECONDS))
        val closing = Thread { song.close(); song.close() }.apply { start() }
        closing.join(500)
        val waited = closing.isAlive
        val early = sink.releasedNow()
        sink.stretchGate!!.countDown()
        fitting.join(10_000)
        closing.join(10_000)
        assertFalse("letting the song go waited for the fitting", waited)
        assertEquals("the song was freed under the fitting", emptyList<Long>(), early)
        assertEquals("the song is freed once, after the fitting", listOf(7L), sink.releasedNow())
        assertTrue("the copy was lost", copy != null)
        assertThrows(IllegalStateException::class.java) { song.stretched(1.1) }
        copy!!.close()
        assertEquals(listOf(7L, 8L), sink.releasedNow())
    }

    // --- One fitting at a time: each takes hundreds of MB, the tempo may move several times meanwhile --

    @Test
    fun theTempoMovedDuringAFittingNeverRunsTwoFittingsAtOnce() {
        sink.stretchGate = CountDownLatch(1)
        NativeEngine.sink = sink
        val song = NativeStems.load("d", "b", "o", "v")!!
        val other = NativeStems.load("d", "b", "o", "v")!!
        val made = java.util.concurrent.ConcurrentLinkedQueue<NativeStems>()
        val first = Thread { song.stretched(1.2)?.let(made::add) }.apply { start() }
        assertTrue("the fitting never began", sink.stretching.await(10, TimeUnit.SECONDS))
        // The tempo moved again, then another song was put in, while the first fitting still runs.
        val next = listOf(song to 1.3, song to 1.4, other to 1.1).map { (s, r) -> Thread { s.stretched(r)?.let(made::add) }.apply { start() } }
        Thread.sleep(500)
        sink.stretchGate!!.countDown()
        (next + first).forEach { it.join(10_000) }
        assertEquals("fittings running at once", 1, sink.mostAtOnce.get())
        assertEquals("a fitting was lost", 4, made.size)
    }

    @Test
    fun aFittingWaitingForASongLetGoIsNotRun() {
        sink.stretchGate = CountDownLatch(1)
        NativeEngine.sink = sink
        val song = NativeStems.load("d", "b", "o", "v")!!
        val first = Thread { song.stretched(1.2) }.apply { start() }
        assertTrue("the fitting never began", sink.stretching.await(10, TimeUnit.SECONDS))
        var refused = false
        val second = Thread { refused = runCatching { song.stretched(1.3) }.isFailure }.apply { start() }
        Thread.sleep(300)
        song.close()
        sink.stretchGate!!.countDown()
        listOf(first, second).forEach { it.join(10_000) }
        assertTrue("a song already let go was fitted again", refused)
        assertEquals(listOf(7L), sink.releasedNow())
    }
}
