package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Lot P-14, S-28b-2: the board while a song of the project is being fitted to its tempo. */
@RunWith(RobolectricTestRunner::class)
class P14FittingTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        /** The length of every sound made, in seconds. */
        val made = ArrayList<Double>()
        val events = ArrayList<String>()
        /** The songs asked for, by their folder's name. */
        val loads = ArrayList<String>()
        /** A song that cannot be read, and what its reading waits for. */
        var unreadable: String? = null
        var loadGate: CountDownLatch? = null
        /** What the fitting to the tempo waits for (seconds of work on a phone), and whether it has begun. */
        var stretchGate: CountDownLatch? = null
        val stretching = CountDownLatch(1)

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 47) events += "play:${value.toInt()}"  // CMD_PLAY_PREVIEW
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.PreviewStems) events += "stems:$sample"
        }
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            synchronized(this) { made += data.size / channels / sampleRate.toDouble() }
            return 1L
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        override fun stemsLoad(paths: Array<String>): Long {
            val song = File(paths[0]).parentFile!!.name
            synchronized(this) { loads += song }
            if (loads.first() == song) loadGate?.await(30, TimeUnit.SECONDS)
            return if (song == unreadable) 0L else 7L
        }
        override fun stemsFromPcm(data: FloatArray): Long = 9L
        override fun stemsFrames(handle: Long): Long = 48_000L * 60
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(count.toInt() * 2) { 0.2f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.2f }
        override fun stemsStretched(handle: Long, ratio: Double): Long {
            stretching.countDown()
            stretchGate?.await(30, TimeUnit.SECONDS)
            return 8L
        }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        sink.loadGate?.countDown()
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
        val id = "croises-${System.nanoTime()}"
        store.save(id, Project(name = id, tempoBpm = bpm, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0, song = listOf(SongPart(0, bars = 4))).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** A project at 100 BPM whose song of 120 BPM is being fitted to its tempo, for as long as the test lasts. */
    private fun fitting(): RhythmViewModel {
        sink.stretchGate = CountDownLatch(1)
        val vm = open(bpm = 100.0)
        vm.useSong(song("chanson"))
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        waitUntil("the fitting never began") { sink.stretching.count == 0L }
        assertTrue("the song is being fitted", vm.remixStretching.value)
        synchronized(sink) { sink.made.clear() }
        return vm
    }

    private fun RhythmViewModel.sends(set: String, dest: StemDestination): String {
        stemBoard.dismissMessage()
        stemBoard.send(StemSelection(set, 3, 96_000, 192_000), dest)
        waitUntil("no answer") { stemBoard.state.value.let { it.busy == null && it.message != null } }
        assertTrue("still being fitted", remixStretching.value)
        return stemBoard.state.value.message.orEmpty()
    }

    @Test
    fun theBoardServesWhileASongIsFitted() {
        val vm = fitting()
        assertFalse("to the library", WAIT in vm.sends("chanson", StemDestination.Mine))
        song("autre", bpm = 90.0)
        assertFalse("a piece of another song on a live pad", WAIT in vm.sends("autre", StemDestination.LivePad(0)))
        assertNotNull(vm.project.value.live.at(0))
        vm.stemBoard.undoLast()
        idle()
        assertNull("« Annuler » during the fitting: ${vm.stemBoard.state.value.message}", vm.project.value.live.at(0))
    }

    /** What needs the copy being made still waits for it (C18-remix-144), and nothing is lost on the way. */
    @Test
    fun aPieceThatNeedsTheCopyStillWaits() {
        val vm = fitting()
        for (dest in listOf(StemDestination.Pad(8), StemDestination.LivePad(1), StemDestination.Instrument, StemDestination.Track(0))) {
            assertTrue("$dest", WAIT in vm.sends("chanson", dest))
        }
        assertEquals("nothing made", 0, synchronized(sink) { sink.made.size })
        sink.stretchGate?.countDown()
        waitUntil("the fitting never ended") { !vm.remixStretching.value }
        vm.stemBoard.dismissMessage()
        vm.stemBoard.send(StemSelection("chanson", 3, 96_000, 192_000), StemDestination.LivePad(1))
        waitUntil("the piece never went") { vm.project.value.live.at(1) != null }
        assertEquals("in time", 2.4, synchronized(sink) { sink.made.last() }, 0.02)
    }

    private companion object {
        const val WAIT = "Patiente un instant"
    }
}
