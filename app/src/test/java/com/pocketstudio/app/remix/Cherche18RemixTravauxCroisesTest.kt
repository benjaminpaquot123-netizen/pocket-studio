package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * CHERCHE-18, zone « remix »: two pieces of work of the Remix at the same time. A listening's late clean-up over the
 * next one, the song taken off while it is being fitted to the tempo, a song chosen while another one loads.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixTravauxCroisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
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
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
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
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @After
    fun tearDown() {
        scope.cancel()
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

    // --- ▶ on a piece, the Remix's listening told to stop first ------------------------------------

    /** What [com.pocketstudio.app.guide.EnginePcmPlayer.play] does with the engine (which a test has not). */
    private inner class PreviewPlayer : GuideListenPlayer {
        @Volatile var asked = false
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean {
            NativeEngine.setPreviewStems(NativeStems.fromPcm(pcm.data))
            NativeEngine.playPreview(true)
            asked = true
            return true
        }
        override fun stop() = Unit
        override fun heard(): Long = 0L
    }

    /** ▶ on a piece of 2 s of the voice; the main thread's clock runs as the real one. What the engine then got. */
    private fun playPiece(hooked: Boolean): List<String> {
        val vm = open()
        vm.useSong(song("chanson"))
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        val remix = RemixViewModel(app)
        idle(500)
        val player = PreviewPlayer()
        val board = StemBoardRouter(scope, vm.stemBoardHost, StemEditor, player)
        val actions = if (hooked) board.beforePlay(remix::stop) else board  // as AppRoot does
        synchronized(sink) { sink.events.clear() }
        val t0 = System.nanoTime()
        var ran = 0L
        actions.play(StemSelection("chanson", 3, 48_000, 48_000 * 3))
        while (!player.asked) {
            assertTrue("the piece was never played", System.nanoTime() - t0 < 30_000_000_000)
            val now = (System.nanoTime() - t0) / 1_000_000
            idle(now - ran)
            ran = now
            Thread.sleep(1)
        }
        println("CHERCHE18 piece ready after $ran ms")
        idle(500)
        return synchronized(sink) { sink.events.toList() }
    }

    @Test
    fun aPieceJustPlayedStaysInTheEngine() {
        val events = playPiece(hooked = true)
        assertTrue("the piece never reached the engine: $events", "stems:9" in events)
        assertFalse("the piece was taken out of the engine just after ▶ (silence): $events", "stems:0" in events.drop(events.indexOf("stems:9")))
    }

    @Test
    fun withoutTheRemixToStopThePieceStays() {
        val events = playPiece(hooked = false)
        assertTrue("the piece never reached the engine: $events", "stems:9" in events)
        assertFalse("$events", "stems:0" in events)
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

    // --- Another song chosen while the first one loads ---------------------------------------------

    /** « A » put in the project, then « B » while « A » is still being read: is « B » ever read? */
    private fun secondSongRead(firstReadable: Boolean): Boolean {
        sink.loadGate = CountDownLatch(1)
        if (!firstReadable) sink.unreadable = "A"
        val vm = open()
        vm.useSong(song("A"))
        waitUntil("the first song was never asked for") { synchronized(sink) { "A" in sink.loads } }
        vm.useSong(song("B"))
        idle()
        assertEquals("B", vm.project.value.remix.setId)
        sink.loadGate!!.countDown()
        repeat(200) { idle(); Thread.sleep(5) }
        return synchronized(sink) { "B" in sink.loads } && vm.stemOverview.value != null
    }

    @Test
    fun theSecondSongLoadsThoughTheFirstCannotBeRead() {
        assertTrue("the song of the project is never read", secondSongRead(firstReadable = false))
    }

    @Test
    fun theSecondSongLoadsAfterTheFirst() {
        assertTrue("the song of the project is never read", secondSongRead(firstReadable = true))
    }
}
