package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot C18T-62, C18-rythme-338: « Couches » on a trimmed pad. The marks are the pad's own sound's; the engine tells
 * that sound (layer 0) from the added ones and plays these whole (engine/host-tests/c18t_62_tests.inc, the proof).
 * Here, the app's half: what reaches the engine is what that rule reads.
 */
@RunWith(RobolectricTestRunner::class)
class C18t62TrimmedPadLayersTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, keeping the start and end the live engine last got for each pad, and the size of its hard layer. */
    private class Heard(private val inner: CommandSink = BenchEngine()) : CommandSink by inner {
        val region = java.util.concurrent.ConcurrentHashMap<Int, Float>()  // pad * 2 + (0 start, 1 end)
        private val size = java.util.concurrent.ConcurrentHashMap<Long, Int>()
        val own = java.util.concurrent.ConcurrentHashMap<Int, Int>()  // frames of layer 0, the pad's own sound
        val hard = java.util.concurrent.ConcurrentHashMap<Int, Int>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == PAD_PARAM && b in 0..1) region[a * 2 + b] = value
            inner.post(target, type, value, a, b)
        }
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long =
            inner.sampleCreate(data, channels, sampleRate).also { size[it] = data.size / channels }
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.PadSample && (index ushr 24) == 127 && (index shr 8 and 0xFF) > 0)
                size[sample]?.let { hard[index and 0xFF] = it }
            if (target == 0L && kind == CommandSink.Install.PadSample && (index ushr 24) != 0 && (index shr 8 and 0xFF) == 1)
                size[sample]?.let { own[index and 0xFF] = it }
            inner.install(target, kind, index, sample)
        }
        /** Frames of the hard hit's sound the engine plays on [pad]. */
        fun played(pad: Int): Int = Math.round((region.getValue(pad * 2 + 1) - region.getValue(pad * 2)) * hard.getValue(pad))
    }

    private val sink = Heard()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun tone(frames: Int) = Pcm(FloatArray(frames) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    /** A pad with a one-second sound, trimmed to [start]..[end]. */
    private fun padOf(start: Float, end: Float): RhythmViewModel {
        val id = "c18-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "C18 couches"))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == "C18 couches" }
        vm.selectPad(2)
        assertTrue(vm.placeOnPad(tone(48_000), "Long", oneShot = true))
        waitUntil("the sound never landed") { vm.project.value.drums.lanes[2].sample != null && vm.sampleTask.value is SampleTask.Idle }
        if (start > 0f || end < 1f) {
            vm.editPadSample(null) { it.copy(start = start, end = end) }
            assertEquals(start, vm.project.value.drums.lanes[2].sample!!.start, 0f)
        }
        return vm
    }

    /** Frames heard of a layer of 24 000 frames, all of them wanted; null: refused, and said. */
    private fun heardOfALayer(vm: RhythmViewModel): Int? {
        val said = vm.notice.value
        val taken = vm.addPadLayer(2, tone(24_000), "Fort")
        waitUntil("the layer never ended") { vm.sampleTask.value !is SampleTask.Busy }
        if (!taken || vm.project.value.drums.lanes[2].sample!!.layers.isEmpty()) {
            assertTrue("a refusal is said", vm.notice.value != null && vm.notice.value != said)
            return null
        }
        waitUntil("the layer never reached the engine") { sink.hard[2] != null }
        return sink.played(2)
    }

    /** Green control: an untrimmed pad, its layer is heard whole. */
    @Test
    fun control_aLayerOfAWholePadIsHeardWhole() {
        assertEquals(24_000, heardOfALayer(padOf(0f, 1f)))
    }

    /** Trimmed: the pad's own sound goes in as layer 0, the added one after it, whole, and the marks stay the pad's. */
    @Test
    fun theEngineGetsWhatItsRuleReads() {
        heardOfALayer(padOf(0.5f, 0.75f))
        assertEquals("the pad's own sound, layer 0", 48_000, sink.own[2])
        assertEquals("the added layer", 24_000, sink.hard[2])
        assertEquals(0.5f, sink.region[4]!!, 0f)
        assertEquals(0.75f, sink.region[5]!!, 0f)
    }

    private companion object { const val PAD_PARAM = 25 }
}
