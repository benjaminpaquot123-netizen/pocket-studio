package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-42-1: a piece sent to Live pad 17 or further (pages B to D) lands there. */
@RunWith(RobolectricTestRunner::class)
class P35LivePadsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val piece = Pcm(FloatArray(3 * 48_000 * 2) { 0.2f }, 2, 48_000)

    @After fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    @Test fun aPieceLandsOnPadSeventeenAndBeyond() {
        val vm = open(Project().let { it.copy(live = it.live.copy(size = 16)) })
        for (pad in listOf(16, 40, 63)) {
            runBlocking(Dispatchers.IO) { vm.stemBoardHost.putOnLivePad(piece, "Voix $pad", pad, 120.0) }
            waitUntil { vm.project.value.live.at(pad) != null }
            assertEquals("Voix $pad", vm.project.value.live.at(pad)!!.name)
        }
        assertEquals("the page keeps its size", 16, vm.project.value.live.size)
        assertTrue("nothing lands on page A", vm.project.value.live.clips.take(16).all { it == null })
    }

    @Test fun updatingAPadOfPageBKeepsItsOneShot() {
        val vm = open(Project().let { it.copy(live = it.live.copy(size = 8)) })
        runBlocking(Dispatchers.IO) { vm.stemBoardHost.putOnLivePad(piece, "Voix", 20, 120.0) }
        val laid = vm.project.value.live.at(20)
        assertNotNull(laid)
        vm.setLiveOneShot(20, true)
        assertTrue(vm.project.value.live.at(20)!!.oneShot)
        runBlocking(Dispatchers.IO) { vm.stemBoardHost.updateLivePad(piece, "Voix refaite", 20, 120.0, 0) }
        val again = vm.project.value.live.at(20)!!
        assertEquals("Voix refaite", again.name)
        assertTrue("the pad still plays once", again.oneShot)
        assertEquals(8, vm.project.value.live.size)
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "p35-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = P35Sink()
        val vm = RhythmViewModel(app)
        waitUntil { vm.project.value.name == id }
        return vm
    }

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 40_000
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "never happened" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }
}

/** A quiet engine for the tests of this lot; a 20 s song whose stems are one sound each. */
internal open class P35Sink : CommandSink {
    private var next = 100L
    override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
    override fun scheduleFrom(target: Long, frame: Long) = Unit
    override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
    @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
    override fun sampleFrames(handle: Long): Long = 48_000L
    override fun sampleRelease(handle: Long) = Unit
    @Synchronized override fun exportCreate(): Long = next++
    override fun exportRender(
        target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long,
        autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int,
    ): ExportResult = ExportResult.Cancelled
    override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
    override fun exportDestroy(target: Long) = Unit
    @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
    override fun stemsFrames(handle: Long): Long = 48_000L * 20
    override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
        FloatArray(maxOf(0L, minOf(count, 48_000L * 20 - start)).toInt() * 2) { 0.1f }
    override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets)
    override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
    override fun stemsRelease(handle: Long): Boolean = true
    override fun stemPosition(): Long = -1L
}
