package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StudioDrums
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
 * CHERCHE-18, zone « remix »: « Faire un kit avec la batterie » over a beat whose bass is the 808 of pad 2, and over
 * no step at all. Red on the frozen code; the controls (no 808, a step under a pad of the kit) are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixKitBatterieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 20 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        /** Where the song's first beat is (s): every phrase starts on a bar counted from it. */
        var firstBeat = 0.0
        val phrases get() = listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).map { (a, b) -> a + firstBeat to b + firstBeat }
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        /** A kick (60 Hz, dying away) twice a second. */
        fun kick(frame: Long): Float {
            val t = (frame % 24_000) / 48_000.0
            return (0.8 * Math.exp(-t * 18) * sin(2 * Math.PI * 60 * t)).toFloat()
        }

        /** A low note of 0.4 s on every beat. */
        fun bass(frame: Long): Float {
            val t = frame / 48_000.0
            return if (t % 0.5 < 0.4) (0.5 * sin(2 * Math.PI * 82.4 * t)).toFloat() else 0f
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
            return FloatArray(n * 2) { i -> if (stem == 0) kick(start + i / 2) else if (stem == 3) voice(start + i / 2) else if (stem == 1) bass(start + i / 2) else 0.1f }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            val from = frames * k / buckets
            val to = frames * (k + 1) / buckets
            var peak = 0f
            var f = from
            while (f < to) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else if (stem == 1) bass(f) else 0.1f)); f += 24 }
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
    private fun stemSet(firstBeat: Double): StemSet {
        val dir = StemStore.dirFor(app, "song-r2")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true))
    }

    private fun beat(drums: DrumPattern, voices: Map<Int, PadVoice> = emptyMap()) = Project(
        tempoBpm = 120.0, drums = drums, padVoices = voices,
        scenes = listOf(Scene("A", drums, label = "Intro")), scene = 0,
        song = listOf(SongPart(0, repeats = 8)),
    ).sanitized()

    private val bass808 = mapOf(StudioDrums.LANE_808 to PadVoice(PadVoice.BASS_808))
    private val steps = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 0).toggle(1, 6).toggle(2, 4)

    private fun open(p: Project): RhythmViewModel {
        val id = "remix-voice-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel, firstBeat: Double = 0.0): StemSet {
        val set = stemSet(firstBeat)
        vm.useSong(set, null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return set
    }

    private fun RhythmViewModel.finish() {
        waitUntil("the analysis never ended") { sampleTask.value !is SampleTask.Busy }
        assertEquals("notes were found", SampleTask.Idle, sampleTask.value)
        idle()
    }

    private fun kit(p: Project): RhythmViewModel {
        val vm = open(p)
        withSong(vm)
        vm.drumsToKit()
        vm.finish()
        assertTrue("a kick of the song is on pad 1", vm.project.value.drums.lanes[0].sample != null)
        return vm
    }

    private fun RhythmViewModel.said() = remixCut.value?.message.orEmpty()

    /** The 808 stays, or what is said names it. */
    @Test
    fun theBassOf808IsNotSilencedWithoutAWord() {
        val vm = kit(beat(steps, bass808))
        val over = vm.project.value.drums.lanes[StudioDrums.LANE_808].sample
        assertTrue("on the 808's pad: ${over?.name}; said: ${vm.said()}", over == null || "808" in vm.said())
    }

    @Test
    fun controlWithoutAn808BothKicksLand() {
        val vm = kit(beat(steps))
        assertTrue(vm.project.value.drums.lanes[1].sample != null)
    }

    @Test
    fun withoutAnyStepNothingIsSaidToPlayIt() {
        val vm = kit(beat(DrumPattern(steps = 16)))
        assertFalse(vm.said(), "tes pas le jouent déjà" in vm.said())
    }

    @Test
    fun controlWithStepsTheySayTheyPlayIt() {
        val vm = kit(beat(steps))
        assertTrue(vm.said(), "tes pas le jouent déjà" in vm.said())
    }
}
