package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.abs

/** LP-40-SUITE: « Quand j'annule la mise en brique, « Ta prise est dans une brique du Live » disparaît. » */
@RunWith(RobolectricTestRunner::class)
class RepT17PrisesBrickTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place: the sounds made (their size) and the audio clips an export installs. */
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
    }

    /** The engine's recorder as it behaves: armed, recording, ended on the bar line asked for, [frames] recorded. */
    private class Recorder(private val frames: Int) : ResampleSource {
        var state = 0
        var started = 0
        @Volatile var finished = 0
        val stopped = ArrayList<Long>()
        override fun start(seconds: Int): Long {
            started++
            state = 0
            return 7L
        }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) {
            stopped += handle
            state = 2
        }
        @Synchronized override fun finish(handle: Long): FloatArray {
            finished++
            val was = state
            state = 2
            return if (was == 0) FloatArray(0) else FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
        }
    }

    private val sink = Sink()

    /** Two bars at 124 BPM, as the engine cuts them (bar line to bar line), and a few frames of a third. */
    private val twoBars = Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt()

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun liveVm(recorder: ResampleSource? = null): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.played.sourceForTest = recorder
    }

    /** The open project made a « Live » one at 124 BPM, page A's first pad taken. */
    private fun RhythmViewModel.asLive() = session.edit { p ->
        PadLive.newProject().let { n ->
            p.copy(name = n.name, tempoBpm = 124.0, live = n.live.withAt(0, LiveClip("k.wav", "Kick", 1)), padLive = PadLiveSet(home = true))
        }
    }

    private fun record(vm: RhythmViewModel, recorder: Recorder) {
        vm.padLive.played.press()
        assertEquals(PlayedTakeUi.Armed, vm.padLive.played.ui.value)
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        assertTrue(vm.padLive.played.ui.value is PlayedTakeUi.Recording)
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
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

    private fun inABrick(): RhythmViewModel {
        val recorder = Recorder(twoBars)
        val vm = liveVm(recorder)
        vm.asLive()
        record(vm, recorder)
        assertTrue(vm.padLive.played.placeInBrick())
        waitFor("the take in a brick") { vm.project.value.audioTracks.any { it.clip != null } }
        assertEquals(SAID, vm.padLive.played.message.value)
        return vm
    }

    @Test
    fun undoingTheBrickTakesItsWordAway() {
        val vm = inABrick()
        vm.undo()
        assertTrue("undone", vm.project.value.audioTracks.none { it.clip != null })
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertNull("it still says the take is in a brick", vm.padLive.played.message.value)
    }

    @Test
    fun theWordStaysWhileTheBrickIsThere() {
        val vm = inABrick()
        vm.session.edit { it.copy(tempoBpm = 126.0) }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        assertEquals(SAID, vm.padLive.played.message.value)
    }

    private companion object {
        const val SAID = "Ta prise est dans une brique du Live (Plus › Briques)."
    }
}
