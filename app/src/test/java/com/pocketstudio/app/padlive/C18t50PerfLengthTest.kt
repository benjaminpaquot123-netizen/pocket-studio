package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.partSteps
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot C18T-50, C18-live-120: « La durée annoncée est celle de la perf que « Annuler » va effacer. » The second perf goes
 * after the first one in the song: its own length is said, not the whole song's (set-up as in [PerfStemsStripVolumeTest]).
 */
@RunWith(RobolectricTestRunner::class)
class C18t50PerfLengthTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place: the sounds made, the audio clips an export installs. */
    private class Sink : CommandSink {
        private var next = 1L
        val created = HashMap<Long, Int>()
        val exportClips = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target != 0L && kind == CommandSink.Install.AudioClip && sample != 0L) exportClips += sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++.also { created[it] = data.size }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 96_000).toLong() / 2
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        /** The transport's step (sixteenths since ▶) and where the engine marked the take's start. */
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
    }

    private val sink = Sink()

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }
    /** A « Live » project with two pads whose sounds are on disk: a loop (A1) and a hit (A9) with a « Fin ». */
    private fun liveWithSounds(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        var files: Pair<String, String>? = null
        vm.viewModelScope.launch {
            val loop = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 24_000) { k -> 0.3f * kotlin.math.sin(k * 0.01f) }, 2, 48_000), "Basse") }
            val hit = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 12_000) { k -> 0.5f * kotlin.math.exp(-k / 9000f) }, 2, 48_000), "Klaxon") }
            vm.padSamples.register(loop.second)
            vm.padSamples.register(hit.second)
            files = loop.first.file to hit.first.file
        }
        waitFor("the pads' sounds") { files != null }
        vm.session.edit { p ->
            PadLive.newProject().let { n ->
                p.copy(
                    name = "Ma soirée", tempoBpm = 120.0, padLive = PadLiveSet(home = true),
                    live = n.live.withAt(0, LiveClip(files!!.first, "Basse", 4)).withAt(8, LiveClip(files!!.second, "Klaxon", 1, oneShot = true, release = 0.3f)),
                )
            }
        }
        return vm
    }

    /** ● REC, the loop and the hit played, Fin: the take written, its pads kept on their track. */
    private fun take(vm: RhythmViewModel) {
        vm.togglePlay()
        sink.step = 5
        vm.togglePerformance()
        sink.step = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.step = 18
        vm.toggleLive(0)  // a loop: waits for its bar line (step 32)
        sink.step = 36
        vm.toggleLive(8)  // a hit: on its beat (step 36)
        sink.step = 40
        vm.toggleLive(0)  // the loop stopped
        sink.step = 60
        vm.togglePerformance()  // ends at the bar line after: 64
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        waitFor("the pads' track") { vm.project.value.padLive.take != null }
    }

    /** A second perf, through Pad Live's own ●: [hit] at step 100, Fin. The first one stays in the song. */
    private fun second(vm: RhythmViewModel) {
        val first = vm.project.value.padLive.take
        sink.step = 80
        vm.padLive.record { vm.togglePerformance() }
        sink.step = 96
        sink.mark = 96
        vm.tickPerformance()
        sink.step = 100
        vm.toggleLive(8)
        sink.step = 110
        vm.padLive.record { vm.togglePerformance() }
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        waitFor("the pads' track") { vm.project.value.padLive.take.let { it != null && it != first } }
    }

    private fun seconds(vm: RhythmViewModel) = vm.project.value.let { p -> p.song.sumOf { p.partSteps(it) } * 15.0 / p.tempoBpm }

    private fun ui(vm: RhythmViewModel, done: Boolean, told: Boolean = false) =
        PadLiveUi(pads = vm.project.value.live, states = List(com.pocketstudio.model.LivePads.ALL) { 0 }, page = 0, pack = "", playing = false, tempoBpm = 120.0, beatsPerBar = 4, canUndo = true, takeDone = done, perfSeconds = perfSeconds(vm.project.value), reserved = if (told) reservedPages(vm.project.value) else emptySet())

    /** Witness: one perf, the line says its length. */
    @Test
    fun theFirstPerfIsSaidWithItsLength() {
        val vm = liveWithSounds()
        val undo = TakeUndo()
        undo.follow(ui(vm, false))
        take(vm)
        undo.follow(ui(vm, true))
        val s = seconds(vm).toInt()
        assertEquals("Annuler efface ta perf (0:%02d) du morceau.".format(s), undo.what)
    }

    /** The second perf goes after the first: « Annuler efface ta perf (…) » says the second's length, what ↶ really takes off. */
    @Test
    fun theSecondPerfIsSaidWithItsOwnLength() {
        val vm = liveWithSounds()
        val undo = TakeUndo()
        undo.follow(ui(vm, false))
        take(vm)
        undo.follow(ui(vm, true))
        val first = seconds(vm)
        undo.follow(ui(vm, false))
        second(vm)
        undo.follow(ui(vm, true))
        val both = seconds(vm)
        assertTrue("the first perf is still there: $first then $both", both > first)
        vm.undo()
        assertEquals("one undo takes the second perf only", first, seconds(vm), 0.01)
        assertEquals("Annuler efface ta perf (0:%02d) du morceau.".format((both - first).toInt()), undo.what)
    }

    /** Fresh review: Pad Live left and opened again, the line still says the second performance's own length. */
    @Test
    fun theSecondPerfKeepsItsOwnLengthOncePadLiveIsOpenedAgain() {
        val vm = liveWithSounds()
        val undo = TakeUndo()
        undo.follow(ui(vm, false, told = true))
        take(vm)
        undo.follow(ui(vm, true, told = true))
        val first = seconds(vm)
        undo.follow(ui(vm, false, told = true))
        second(vm)
        undo.follow(ui(vm, true, told = true))
        val own = "Annuler efface ta perf (0:%02d) du morceau.".format((seconds(vm) - first).toInt())
        assertEquals(own, undo.what)
        val again = TakeUndo()
        again.follow(ui(vm, true, told = true))
        assertEquals(own, again.what)
    }
}
