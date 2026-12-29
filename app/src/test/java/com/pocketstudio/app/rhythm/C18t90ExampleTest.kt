package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.instrumentTracks
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-rythme-251 and 252: an example of the glossary or a demo of the library listened to leaves the open project as it was. */
@RunWith(RobolectricTestRunner::class)
class C18t90ExampleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        val stems = ArrayList<Long>()
        private var next = 100L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.Stems) stems += sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        @Synchronized fun clear() { posts.clear(); stems.clear() }
        @Synchronized fun of(type: Int, a: Int) = posts.filter { it.type == type && it.a == a }
    }

    private val sink = Sink()
    private var vm: RhythmViewModel? = null

    @After
    fun tearDown() {
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        pass(50)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18s-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = id))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val v = RhythmViewModel(app)
        waitUntil("the project never opened") { v.project.value.name == id }
        files.forEach { f -> waitUntil("the sound never loaded") { v.padSamples.native(f) != null } }
        v.engineStarted()
        pass()
        vm = v
        return v
    }

    /** What the glossary and the library do: [p] described to a private engine by the open project's own sync. */
    private fun listen(v: RhythmViewModel, p: Project) {
        val job = OfflineExport(preview = true)
        NativeEngine.captureInto(job) { v.syncEngine(p) }
        job.close()
        pass()
    }

    private fun withSong(): RhythmViewModel {
        val v = open(Project(tempoBpm = 120.0))
        val dir = StemStore.dirFor(app, "c18-example")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        v.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil("the stems never loaded") { v.stemOverview.value != null }
        pass()
        sink.clear()
        return v
    }

    @Test
    fun anExampleListenedToLeavesTheSeparatedSongLoaded() {
        val v = withSong()
        listen(v, Project())
        assertTrue("the four waves of the song are gone from Remix", v.stemOverview.value != null)
    }

    /** The same when the project listened to has a separated song of its own. */
    @Test
    fun anExampleWithItsOwnSongLeavesMineLoaded() {
        val v = withSong()
        listen(v, Project(remix = com.pocketstudio.model.Remix(setId = "c18-other", name = "Autre")))
        assertTrue("the four waves of the song are gone from Remix", v.stemOverview.value != null)
        v.setStemVolume(0, 0.5f)
        pass()
        assertTrue("the live engine lost the song: ${sink.stems}", sink.stems.none { it == 0L })
    }

    /** Then a stem's volume moved: the song is not taken from the engine. */
    @Test
    fun aStemsVolumeAfterAnExampleDoesNotTakeTheSongAway() {
        val v = withSong()
        listen(v, Project())
        v.setStemVolume(0, 0.5f)
        pass()
        assertTrue("the live engine lost the song: ${sink.stems}", sink.stems.none { it == 0L })
    }

    /** Control: the same volume, no example listened to. */
    @Test
    fun control_aStemsVolumeAloneDoesNotTakeTheSongAway() {
        val v = withSong()
        v.setStemVolume(0, 0.5f)
        pass()
        assertTrue("${sink.stems}", sink.stems.none { it == 0L })
    }

    private fun onSecondTrack(): RhythmViewModel {
        val v = open(Project().addTrack("Basse")!!)
        val id = v.project.value.instrumentTracks.last().id
        assertTrue("a second track", id != 0)
        v.selectTrack(id)
        pass()
        assertEquals(id to id, v.selectedTrack.value to NativeEngine.liveTrack)
        return v
    }

    @Test
    fun anExampleListenedToKeepsTheChosenTrack() {
        val v = onSecondTrack()
        val id = v.selectedTrack.value
        listen(v, Project())
        assertEquals("the track shown, the track the keys play", id to id, v.selectedTrack.value to NativeEngine.liveTrack)
    }

    /** Control: an example that has that track too changes nothing. */
    @Test
    fun control_anExampleWithTheSameTrackKeepsIt() {
        val v = onSecondTrack()
        val id = v.selectedTrack.value
        listen(v, Project().addTrack("Basse")!!)
        assertEquals(id to id, v.selectedTrack.value to NativeEngine.liveTrack)
    }
}
