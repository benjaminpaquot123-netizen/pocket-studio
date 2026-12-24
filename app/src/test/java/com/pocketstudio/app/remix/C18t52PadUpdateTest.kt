package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone remix (red tests, nothing repaired): a piece moved after it was put on a pad, a send taken back. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t52PadUpdateTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine stand-in holding a 60 s song, the same level everywhere. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 60
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        val id = "c18-maj-${System.nanoTime()}"
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(2, 4)
        ProjectStore(File(app.filesDir, "projects"))
            .save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        val dir = StemStore.dirFor(app, "song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 60.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        return vm
    }

    @Test
    fun updatingALivePadKeepsWhatWasSetOnIt() {
        val vm = open()
        vm.stemBoard.send(StemSelection("song", 3, 96_000, 192_000), StemDestination.LivePad(4))
        waitUntil("the piece on the pad") { vm.project.value.live.at(4) != null && vm.stemBoard.state.value.busy == null }
        vm.setLiveGain(4, 0.4f)
        vm.setLiveOneShot(4, true)
        val old = vm.project.value.live.at(4)!!
        assertEquals(0.4f, old.gain, 0.001f)
        // « Fin » moved, then « Mettre à jour aussi ».
        vm.stemBoard.send(StemSelection("song", 3, 96_000, 240_000), StemDestination.LivePads(listOf(4)))
        waitUntil("the pad brought up to date") { vm.project.value.live.at(4)!!.file != old.file }
        val now = vm.project.value.live.at(4)!!
        assertEquals("volume and « une fois » of the pad", 0.4f to true, now.gain to now.oneShot)
    }
}
