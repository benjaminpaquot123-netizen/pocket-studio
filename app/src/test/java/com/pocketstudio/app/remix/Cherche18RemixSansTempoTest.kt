package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import kotlin.math.sin

/**
 * CHERCHE-18, zone « remix »: a song whose tempo was not found (0): « Partir de la mesure N » must move
 * where the song starts, or not be offered. Red on the frozen code; the controls (120 BPM) are green.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h850dp-xxhdpi")
class Cherche18RemixSansTempoTest {
    @get:Rule
    val rule = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** The song: 180 s at 48 kHz, the voice (stem 3) sings from 2 s, 8 s and 14 s after the first beat. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * SECONDS
        /** Where the song's first beat is (s): every phrase starts on a bar counted from it. */
        var firstBeat = 0.0
        val phrases get() = listOf(2.0 to 3.5, 8.0 to 10.0, 14.0 to 15.5).map { (a, b) -> a + firstBeat to b + firstBeat }
        /** The last stem start (frame) each engine got (0: the live one). */
        val stemStart = HashMap<Long, Int>()
        val extracted = ArrayList<Pair<Long, Long>>()
        /** The song the live engine plays (7: as separated, 8: the copy fitted to the tempo). */
        @Volatile var playing = 0L

        fun voice(frame: Long): Float {
            val t = frame / 48_000.0
            return if (phrases.any { (a, b) -> t >= a && t < b }) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 32) stemStart[target] = a  // CMD_STEM_START
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.Stems) playing = sample
        }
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
        /** Copies asked for, and how many of the first ones fail (no memory). */
        val tries = java.util.concurrent.atomic.AtomicInteger()
        @Volatile var failing = 0
        override fun stemsStretched(handle: Long, ratio: Double): Long = if (tries.incrementAndGet() <= failing) 0L else 8L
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

    private fun open(p: Project): RhythmViewModel {
        val id = "remix-voice-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** A beat alone (no song yet) at [bpm], then a separated song of 180 s at [songBpm] put in it. */
    private fun songOf(songBpm: Double): RhythmViewModel {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8)
        val vm = open(Project(tempoBpm = 120.0, drums = drums, scenes = listOf(Scene("A", drums)), scene = 0).sanitized())
        val dir = StemStore.dirFor(app, "song-no-tempo")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", SECONDS.toDouble(), SongInfo(bpm = songBpm, firstBeat = 0.0, root = 9, minor = true)), null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        return vm
    }

    /** The Remix page of a song at [songBpm], « Mesure suivante » touched four times: (the line shown, frames its start moved). */
    private fun fourBarsOn(songBpm: Double): Pair<String?, Long> {
        val before = Remix("set", "Ma chanson", songBpm = songBpm, seconds = 40.0)
        var remix by mutableStateOf(before)
        rule.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = remix, projectBpm = 120.0), RemixActions(setStartBar = { remix = remix.copy(startBar = it) }))
            }
        }
        if (rule.onAllNodesWithTag("remix_bar_next").fetchSemanticsNodes().isNotEmpty()) repeat(4) {
            rule.onNodeWithTag("remix_bar_next").performScrollTo().performClick()
            rule.waitForIdle()
        }
        val line = rule.onAllNodesWithTag("remix_start_bar").fetchSemanticsNodes().firstOrNull()
            ?.config?.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }
        return line to remix.startFrame(48_000) - before.startFrame(48_000)
    }

    /** C18-remix-191: a bar that is not heard is never shown as the start. */
    @Test
    fun aBarThatIsNotHeardIsNotShown() {
        val (line, moved) = fourBarsOn(0.0)
        assertFalse("« $line » but the start moved by $moved frames", line?.contains("mesure 5") == true && moved == 0L)
    }

    @Test
    fun controlAt120TheStartMoves() {
        val (line, moved) = fourBarsOn(120.0)
        assertEquals("Partir de la mesure 5 de la chanson" to 4 * 96_000L, line to moved)
    }

    /** The middle of a waveform touched: (the start the engine got moved, something was said). */
    private fun waveTouched(songBpm: Double): Pair<Boolean, String?> {
        val vm = songOf(songBpm)
        repeat(20) { idle() }
        vm.dismissNotice()
        val before = sink.stemStart[0L]
        vm.setRemixStartAt(0.5f)
        repeat(20) { idle() }
        return (sink.stemStart[0L] != before) to vm.notice.value
    }

    /** C18-remix-191: « touche une forme d'onde pour partir de là » does it, or says why not. */
    @Test
    fun aWaveTouchedMovesTheStartOrSaysWhy() {
        val (moved, said) = waveTouched(0.0)
        assertTrue("nothing moved, nothing said", moved || said != null)
    }

    @Test
    fun controlAt120AWaveTouchedMovesTheStart() = assertTrue(waveTouched(120.0).first)

    private companion object {
        const val SECONDS = 180
    }
}
