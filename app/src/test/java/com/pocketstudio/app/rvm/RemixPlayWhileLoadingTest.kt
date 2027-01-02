package com.pocketstudio.app.rvm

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

/**
 * Remix v37.4, n° 1: « Quand je mets ma chanson et que j'appuie sur ▶, elle s'entend dans les 3 secondes ; si elle
 * se charge encore, je vois "chargement" et elle part toute seule une fois prête. »
 * Benjamin's log: ▶ at 15:44:38.5, the song loaded at 15:44:43.2, then silence. The engine starts the stems only
 * on a transport start that finds them installed: a ▶ before the load ends plays them never.
 */
@RunWith(RobolectricTestRunner::class)
class RemixPlayWhileLoadingTest {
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

    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-v374-play")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    @Test
    fun playPressedDuringTheLoadStartsTheSongOnceItIsReady() {
        val id = "v374-play-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { this.vm = it }
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.useSong(stemSet())
        waitUntil("the load never started") { vm.remixLoading.value }
        // ▶ while the song is still loading.
        vm.togglePlay()
        repeat(5) { idle() }
        assertTrue("« chargement » is said while ▶ waits for the song: ${vm.notice.value}", vm.notice.value?.contains("harge") == true)
        sink.release.countDown()
        waitUntil("the stems never loaded") { !vm.remixLoading.value && "stems" in sink.events }
        repeat(10) { idle() }
        val ev = sink.events.toList()
        val stems = ev.indexOf("stems")
        assertTrue("▶ starts the transport once the song is in the engine (else it plays silence): $ev", ev.lastIndexOf("play") > stems)
        assertTrue("it plays at the end: $ev", vm.transport.value.playing)
    }

    /** Review of the lot (moyen): ▶ during the load, then « Accueil » (it stops all): the song never starts by itself. */
    @Test
    fun aWaitingPlayIsCalledOffByStop() {
        val id = "v374-stop-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0, drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { this.vm = it }
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.useSong(stemSet())
        waitUntil("the load never started") { vm.remixLoading.value }
        vm.togglePlay()
        repeat(5) { idle() }
        vm.stop()
        repeat(5) { idle() }
        assertTrue("« chargement » goes with the wait: ${vm.notice.value}", vm.notice.value?.contains("harge") != true)
        sink.release.countDown()
        waitUntil("the stems never loaded") { !vm.remixLoading.value && "stems" in sink.events }
        repeat(10) { idle() }
        assertTrue("the song started by itself after a stop: ${sink.events.toList()}", !vm.transport.value.playing && "play" !in sink.events)
    }
}
