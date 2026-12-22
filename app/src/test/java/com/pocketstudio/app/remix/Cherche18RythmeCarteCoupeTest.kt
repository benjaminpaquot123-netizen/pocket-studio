package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.kitName
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.remixEndBars
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** C18-rythme: the « last cut » card once the pad it names holds something else. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCarteCoupeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz, the voice (stem 3) sings 2-4 s phrases from 2 s, 8 s and 14 s. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        val phrases = listOf(2.0 to 4.5, 8.0 to 11.0, 14.0 to 16.0)
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 32) stemStart[target] = a  // CMD_STEM_START
        }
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
        @Synchronized override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            extracted += start to count
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            val from = frames * k / buckets
            val to = frames * (k + 1) / buckets
            var peak = 0f
            var f = from
            while (f < to) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else 0.1f)); f += 24 }
            peak
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private val sink = Sink()

    @After
    fun tearDown() {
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

    /** A separated song on the phone, as the separation leaves it. */
    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-r2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** Intro (8 bars, the kick on pad 1 and the snare on pad 3), Drop (8 bars, the same beat). */
    private fun beat(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8).toggle(2, 4).toggle(2, 12)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Drop")), scene = 0,
            song = listOf(SongPart(0, repeats = 8), SongPart(1, repeats = 8)),
        ).sanitized()
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "remix-voice-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel, heard: List<Boolean>? = null): StemSet {
        val set = stemSet()
        vm.useSong(set, heard)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    /** A voice cut on pad 9: the card says so. */
    private fun cutOnPadNine(): RhythmViewModel {
        val vm = open(beat())
        withSong(vm)
        vm.setRemixStartBar(1)
        vm.stemToPad(3, 2)
        vm.confirmStemPad()
        waitUntil("the cut never landed") { vm.remixCut.value != null }
        assertEquals("Voix 1", vm.project.value.drums.lanes[8].sample!!.name)
        return vm
    }

    @Test
    fun theCardGoesWhenThePadsSoundIsTakenOff() {
        val vm = cutOnPadNine()
        vm.selectPad(8)
        vm.removeSample()
        assertNull("the pad is back on the kit's sound", vm.project.value.drums.lanes[8].sample)
        assertNull("the card: ${vm.remixCut.value?.message}", vm.remixCut.value)
    }

    @Test
    fun theCardNeverTrimsAnotherSoundPutOnThePad() {
        val vm = cutOnPadNine()
        vm.editPadSampleOf(8, null) { com.pocketstudio.model.PadSample(file = "other.wav", name = "Autre") }
        assertEquals("Autre", vm.project.value.drums.lanes[8].sample!!.name)
        // The card still shown for « Voix 1 »: its « Début » handle, as AppRoot wires it.
        vm.remixCut.value?.let { vm.editCut("start") { s -> s.copy(start = 0.3f) } }
        assertEquals("the other sound's start", 0f, vm.project.value.drums.lanes[8].sample!!.start, 0f)
    }

    @Test
    fun control_theCardTrimsItsOwnCut() {
        val vm = cutOnPadNine()
        vm.editCut("start") { s -> s.copy(start = 0.3f) }
        assertEquals(0.3f, vm.project.value.drums.lanes[8].sample!!.start, 0f)
        assertNotNull(vm.remixCut.value)
    }
}
