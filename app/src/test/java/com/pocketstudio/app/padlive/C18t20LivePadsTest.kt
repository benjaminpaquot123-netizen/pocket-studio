package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.addAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-20, copied from the search tests: red proofs on Pad Live (pads, packs, challenge stars, « Enregistrer ce que je joue »). */
@RunWith(RobolectricTestRunner::class)
class C18t20LivePadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        var refuse = false
        override fun start(seconds: Int): Long { state = 0; return if (refuse) 0L else 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    private fun record(vm: RhythmViewModel, recorder: Recorder) {
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** The eight audio tracks taken: « Dans une brique » is refused in words, the take still waits for a place. */
    @Test
    fun aTakeRefusedByTheBricksIsKept() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.session.edit { p ->
            var q = p
            while (true) q = q.addAudioTrack() ?: break
            q.copy(audioTracks = q.audioTracks.mapIndexed { i, t -> t.copy(clip = AudioClip("v$i.wav", "Voix $i", 2.0)) })
        }
        assertEquals("the eight taken", 8, vm.project.value.audioTracks.count { it.clip != null })
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        vm.padLive.played.placeInBrick()
        // The refusal is read and closed by the take itself (C18T-05): it shows as the take waiting again.
        val said = mutableSetOf(vm.padLive.played.message.value)
        waitFor("refused") { said += vm.padLive.played.message.value; vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertTrue("never said to be in a brick: $said", said.none { it != null && "est dans une brique" in it })
        assertNotNull("the refusal is said", vm.padLive.played.message.value)
        assertTrue("in no brick", vm.project.value.audioTracks.none { !it.clip!!.name.startsWith("Voix") })
        assertNotNull("the take is lost, said: « ${vm.padLive.played.message.value} »", vm.padLive.played.takeForTest)
    }
}
