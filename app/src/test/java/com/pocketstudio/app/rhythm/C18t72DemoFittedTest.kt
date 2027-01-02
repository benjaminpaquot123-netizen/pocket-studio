package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import java.io.File
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18-rythme-462: a demo listened to while the open project has a pad fitted to the tempo, then the project exported. */
@RunWith(RobolectricTestRunner::class)
class C18t72DemoFittedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int, val b: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        val pads = ArrayList<Pair<Long, Long>>()
        private var next = 100L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.PadSample && index == 0) pads += target to sample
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
        @Synchronized fun clear() { posts.clear(); pads.clear() }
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
        val id = "c18t72d-${System.nanoTime()}"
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

    private val loop = PadSample("a.wav", "Boucle", fitBeats = 4)

    private fun fitted(): RhythmViewModel {
        val v = open(Project(tempoBpm = 120.0).let { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = loop) else l })) }, "a.wav")
        val s = v.project.value.drums.lanes[0].sample!!
        // The fake engine stretches nothing: the copy is put where the worker puts it.
        v.padSamples.registerStretch(v.padSamples.keyOf(s, 120.0), NativeSample.create(FloatArray(48_000), 1, 48_000))
        v.syncEngine()
        pass(400)
        assertTrue("the fitted copy is there", v.padSamples.missingStretches(listOf(s), 120.0).isEmpty())
        return v
    }

    /** The sound the file's private engine gets for pad 1, and the one the phone plays. */
    private fun exported(v: RhythmViewModel): Pair<Long?, Long?> {
        sink.clear()
        v.syncEngine()
        val phone = sink.pads.lastOrNull { it.first == 0L }?.second
        sink.clear()
        val job = OfflineExport()
        NativeEngine.captureInto(job) { v.syncEngine(v.project.value) }
        job.close()
        return sink.pads.lastOrNull { it.first != 0L }?.second to phone
    }

    @Test
    fun aDemoListenedToKeepsThePadFittedInTheNextExport() {
        val v = fitted()
        val before = exported(v).first
        listen(v, Project())
        sink.clear()
        val job = OfflineExport()
        NativeEngine.captureInto(job) { v.syncEngine(v.project.value) }
        job.close()
        assertEquals("the loop fitted to the tempo is in the file", before, sink.pads.lastOrNull { it.first != 0L }?.second)
    }

    /** Control: the same export, no demo listened to. */
    @Test
    fun control_withoutADemoTheExportHasTheFittedPad() {
        val v = fitted()
        val (file, phone) = exported(v)
        assertTrue("a sound was sent", file != null && file != 0L)
        assertEquals(phone, file)
    }

    /** A demo's own fitted pad, its copy not made: never the open project's sound in its place. */
    @Test
    fun aDemosFittedPadNeverGetsTheProjectsSound() {
        val v = fitted()
        val mine = exported(v).first
        sink.clear()
        val other = PadSample("b.wav", "Autre", fitBeats = 4)
        listen(v, Project(tempoBpm = 90.0).let { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = other) else l })) })
        assertTrue("the demo got ${sink.pads}", sink.pads.none { it.first != 0L && it.second == mine })
    }
}
