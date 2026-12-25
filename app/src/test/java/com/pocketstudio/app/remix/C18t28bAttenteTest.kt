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
import org.junit.After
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

/** Lot C18T-28B, C18-remix-180: a ▶ waiting for the song, then the song is taken out, or ● and ■. */
@RunWith(RobolectricTestRunner::class)
class C18t28bAttenteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    private class Sink : CommandSink {
        private var next = 100L
        val release = CountDownLatch(1)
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
            release.await(60, TimeUnit.SECONDS)
            return synchronized(this) { next++ }
        }
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(0)
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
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

    private fun stemSet(id: String = "c18-wait"): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** A project open, a song being read, ▶ pressed: it waits, and says so. */
    private fun waiting(): RhythmViewModel {
        val id = "c18-wait-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { this.vm = it }
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.useSong(stemSet())
        waitUntil("the load never started") { vm.remixLoading.value }
        vm.togglePlay()
        repeat(5) { idle() }
        assertTrue("▶ waits and says so", vm.notice.value?.contains("harge") == true)
        return vm
    }

    private fun loaded(vm: RhythmViewModel) {
        sink.release.countDown()
        waitUntil("the load never ended") { !vm.remixLoading.value }
        repeat(20) { idle(); Thread.sleep(5) }
    }

    @Test
    fun theSongTakenOutTakesItsLoadingMessageAway() {
        val vm = waiting()
        vm.clearRemix()
        loaded(vm)
        assertTrue("no song any more, nothing loads, and the app still says « ${vm.notice.value} »", vm.notice.value?.contains("harge") != true)
    }

    /** « Annuler » takes the song out as « Retirer du morceau » does. */
    @Test
    fun theSongTakenOutByUndoDoesNotLeaveAWait() {
        val vm = waiting()
        vm.undo()
        waitUntil("undo kept the song") { vm.project.value.remix.setId == null }
        loaded(vm)
        assertTrue("no song any more, and the app still says « ${vm.notice.value} »", vm.notice.value?.contains("harge") != true)
        vm.useSong(stemSet("c18-wait-2"))
        waitUntil("the second song never loaded") { "stems" in sink.events }
        repeat(10) { idle() }
        assertTrue("the song put later starts by itself: ${sink.events.toList()}", !vm.transport.value.playing && "play" !in sink.events)
    }

    /** The same, nothing waited for: the message goes at once, and a song put before the first one is read does not start. */
    @Test
    fun undoThenAnotherSongBeforeTheReadEndsDoesNotStartByItself() {
        val vm = waiting()
        vm.undo()
        waitUntil("undo kept the song") { vm.project.value.remix.setId == null }
        repeat(5) { idle() }
        assertTrue("the first song is still being read", vm.remixLoading.value)
        val said = vm.notice.value
        vm.useSong(stemSet("c18-wait-2"))
        sink.release.countDown()
        waitUntil("the second song never loaded") { "stems" in sink.events }
        repeat(10) { idle() }
        assertTrue("the song put later starts by itself: ${sink.events.toList()}", !vm.transport.value.playing && "play" !in sink.events)
        assertTrue("no song any more, and the app still says « $said »", said?.contains("harge") != true)
    }

    @Test
    fun anotherSongPutLaterDoesNotStartByItself() {
        val vm = waiting()
        vm.clearRemix()
        loaded(vm)
        vm.dismissNotice()
        vm.useSong(stemSet("c18-wait-2"))
        waitUntil("the second song never loaded") { "stems" in sink.events }
        repeat(10) { idle() }
        assertTrue("the song put later starts by itself: ${sink.events.toList()}", !vm.transport.value.playing && "play" !in sink.events)
    }

    @Test
    fun controlAnotherSongPutWithoutAWaitDoesNotStart() {
        val vm = waiting()
        vm.togglePlay()
        vm.clearRemix()
        loaded(vm)
        vm.useSong(stemSet("c18-wait-2"))
        waitUntil("the second song never loaded") { "stems" in sink.events }
        repeat(10) { idle() }
        assertTrue(!vm.transport.value.playing && "play" !in sink.events)
    }

    @Test
    fun recordingThenStopIsTheLastWord() {
        val vm = waiting()
        vm.toggleRecord()
        waitUntil("● never started") { vm.transport.value.playing }
        vm.togglePlay()
        repeat(3) { idle() }
        assertTrue("■ stopped it", !vm.transport.value.playing)
        loaded(vm)
        assertTrue("■ was pressed, the music starts again by itself: ${sink.events.toList()}", !vm.transport.value.playing)
    }
}
