package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.remixSteps
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-57B, C18-remix-17 (from CHERCHE-18): « Partir de la mesure N de la chanson » and the song's end. */
@RunWith(RobolectricTestRunner::class)
class C18t57bRemixStartTest {
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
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
        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.1f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        File(app.filesDir, "stems").deleteRecursively()
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        val id = "remix-depart-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project().copy(name = id, tempoBpm = 120.0))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        val dir = StemStore.dirFor(app, "song-depart").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val set = StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        vm.useSong(set, null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return vm
    }

    /** A song of 20 s at 120 BPM: ten bars. « Mesure suivante » touched fifteen times. */
    @Test
    fun theSongsStartStopsAtItsLastBarOrSaysTheSongIsOver() {
        val vm = open()
        assertTrue("the song is heard from its first bar", vm.project.value.remixSteps() > 0)
        val before = vm.notice.value
        repeat(15) { vm.setRemixStartBar(vm.project.value.remix.startBar + 1) }
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        val said = vm.notice.value.takeIf { it != before }
        assertTrue(
            "start at bar ${vm.project.value.remix.startBar + 1} of a song of ten bars: ${vm.project.value.remixSteps()} steps heard, said: $said",
            vm.project.value.remixSteps() > 0 || said != null,
        )
    }

    /** The last bar is reached and heard, a bar inside the song is left alone. */
    @Test
    fun theTenthBarIsTheLastStart() {
        val vm = open()
        vm.setRemixStartBar(3)
        assertEquals(3, vm.project.value.remix.startBar)
        vm.setRemixStartBar(40)
        assertEquals("bar 10 of ten", 9, vm.project.value.remix.startBar)
        assertTrue(vm.project.value.remixSteps() > 0)
    }

    /** A song whose length is not known keeps the plain bound. */
    @Test
    fun aSongOfUnknownLengthStartsWhereAsked() {
        NativeEngine.sink = null
        val vm = RhythmViewModel(app)
        vm.session.edit { it.copy(tempoBpm = 120.0, remix = Remix(setId = "absent", name = "Boys", songBpm = 120.0)) }
        vm.setRemixStartBar(40)
        assertEquals(40, vm.project.value.remix.startBar)
    }
}
