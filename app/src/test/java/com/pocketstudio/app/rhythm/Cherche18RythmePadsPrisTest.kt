package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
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
import kotlin.math.sin

/**
 * CHERCHE-18, zone « rythme »: « Tous les pads servent déjà : vide un pad… », when it is said and what doing it changes.
 * Red on the frozen code; the `control_` tests are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePadsPrisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Stands in for the engine, with a 20 s song whose voice (stem 3) sings three phrases. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        fun voice(f: Long): Float {
            val t = f / 48_000.0
            return if (t in 2.0..4.5 || t in 8.0..11.0 || t in 14.0..16.0) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            var peak = 0f
            var f = frames * k / buckets
            while (f < frames * (k + 1) / buckets) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else 0.1f)); f += 24 }
            peak
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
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

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "c18-plein-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun opened(p: Project): RhythmViewModel {
        val vm = open(p)
        val dir = StemStore.dirFor(app, "song-c18").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)), null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return vm
    }

    /** What « Mettre la voix sur les pads » says when it refuses; null: the voice is on the pads. */
    private fun RhythmViewModel.refusal(): String? {
        dismissSampleError()
        splitVoice()
        waitUntil("the voice was never cut") { remixCut.value != null || sampleTask.value is SampleTask.Failed }
        return (sampleTask.value as? SampleTask.Failed)?.message
    }

    /** Sounds of a pack on pads [lanes], each played once. */
    private fun kitOn(lanes: IntRange) = Project(tempoBpm = 120.0, drums = lanes.fold(DrumPattern(steps = 16)) { d, lane ->
        d.withSample(lane, PadSample("s$lane.wav", "Son $lane")).toggle(lane, 4)
    })

    @Test
    fun padsOneToEightEmptyAreNotSaidAllTaken() {
        val said = opened(kitOn(8..15)).refusal().orEmpty()
        assertFalse("pads 1 to 8 are empty: « $said »", said.contains("Tous les pads"))
    }

    /** « vide un pad », done on pad 3: neither step nor sound. */
    @Test
    fun aPadEmptiedAsSaidLiftsTheRefusal() {
        val vm = opened(kitOn(0..15))
        assertTrue(vm.refusal().orEmpty().contains("vide un pad"))
        vm.selectPad(2)
        vm.clearPad()
        vm.removeSample()
        assertEquals("pad 3 is empty now, still refused", null, vm.refusal())
    }

    @Test
    fun control_aSparePadWithNeitherStepNorSoundLiftsTheRefusal() {
        val vm = opened(kitOn(0..15))
        assertTrue(vm.refusal().orEmpty().contains("vide un pad"))
        vm.selectPad(9)
        vm.clearPad()
        vm.removeSample()
        assertEquals(null, vm.refusal())
        assertTrue(vm.project.value.drums.lanes[9].sample!!.name.startsWith("Voix"))
    }
}
