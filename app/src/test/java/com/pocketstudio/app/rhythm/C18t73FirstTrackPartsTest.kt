package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-73 (C18-rythme-107): a track added in the deleted first one's place is heard in every part of the song. */
@RunWith(RobolectricTestRunner::class)
class C18t73FirstTrackPartsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that takes everything and plays nothing. */
    private class Sink : CommandSink {
        private var next = 100L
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
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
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

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink): RhythmViewModel {
        val id = "c18y-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        pass(500)
        return vm
    }

    /** Silent in the first part, deleted, another added: the new one is heard in the first part. */
    @Test
    fun theTrackAddedAfterTheFirstIsDeletedIsHeardEverywhere() {
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0, muted = setOf("inst:0")), SongPart(1))).sanitized()
        assertFalse("the first track is silent in part 1", p.song[0].plays("inst:0"))
        val vm = open(p, Sink())
        vm.deleteTrack(0)
        pass(100)
        vm.addTrack()
        pass(100)
        val now = vm.project.value
        assertFalse("a track in the first place", now.firstTrackHidden)
        assertTrue("the new track in part 1", now.song[0].plays("inst:0"))
    }
}
