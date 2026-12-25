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
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.Preset
import com.pocketstudio.engine.SoundFont
import org.junit.Before
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowToast

/** The engine's SoundFont calls, answered without the native library: one kit, short sounds. */
@Implements(NativeEngine::class)
class T1804FontEngine {
    @Implementation
    fun soundFontLoad(path: String): Long = 1L

    @Implementation
    fun soundFontPresets(handle: Long): Array<String> = arrayOf("128|0|Studio")

    @Implementation
    fun soundFontRenderNote(handle: Long, preset: Int, note: Int, velocity: Float, holdFrames: Int, frames: Int): FloatArray = FloatArray(4_800) { 0.3f }

    @Implementation
    fun soundFontClose(handle: Long) = Unit
}

/** Lot T18-04, two messages that name the page: the place named is the one the mode shows. */
@RunWith(RobolectricTestRunner::class)
class T1804PageNamedTest {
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

    @Before
    fun simpleAgain() = mode(simple = true)

    private fun mode(simple: Boolean) = SettingsStore.update(app) { it.copy(simpleMode = simple) }

    // C18-rythme-467: « couper la voix » with every pad taken names the pads that can be emptied.

    private fun voiceCutWithEveryPadTaken(): String {
        val p = beat()
        var d = p.drums
        for (lane in 0 until DrumPattern.PAD_COUNT) if (d.lanes[lane].hits.isEmpty()) d = d.toggle(lane, 15)
        val vm = open(p.copy(drums = d))
        withSong(vm)
        vm.splitVoice()
        idle()
        return (vm.sampleTask.value as SampleTask.Failed).message
    }

    @Test
    fun cuttingTheVoiceNamesThePadsToEmpty() =
        assertEquals("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout).", voiceCutWithEveryPadTaken())

    @Test
    fun cuttingTheVoiceNamesBatterieInTheFullMode() {
        mode(simple = false)
        assertEquals("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout).", voiceCutWithEveryPadTaken())
    }

    // C18-rythme-239: a kit put on the pads names the page of the pads.

    private fun kitSaid(): String? {
        val vm = open(beat())
        NativeEngine.sink = null  // banks are not loaded with a sink
        val font = SoundFont.load(File("any.sf2"))!!
        vm.fontForTest(font)
        NativeEngine.sink = sink
        vm.loadKit(Preset(0, 128, 0, "Studio"))
        waitUntil("no kit on the pads") { vm.sampleTask.value !is SampleTask.Busy && ShadowToast.getTextOfLatestToast() != null }
        return ShadowToast.getTextOfLatestToast()
    }

    /** The bank shown, as loaded from its file. */
    @Suppress("UNCHECKED_CAST")
    private fun RhythmViewModel.fontForTest(font: SoundFont) {
        val field = RhythmViewModel::class.java.getDeclaredField("fonts").apply { isAccessible = true }
        (field.get(this) as HashMap<String, SoundFont>)[bankId.value] = font
    }

    @Test
    @Config(shadows = [T1804FontEngine::class])
    fun aKitNamesBatterieInTheFullMode() {
        mode(simple = false)
        assertEquals("Kit « Studio » sur les pads : va dans Batterie (Annuler possible).", kitSaid())
    }

    @Test
    @Config(shadows = [T1804FontEngine::class])
    fun control_aKitNamesRythmeInTheSimpleMode() =
        assertEquals("Kit « Studio » sur les pads : va dans Rythme (Annuler possible).", kitSaid())
}
