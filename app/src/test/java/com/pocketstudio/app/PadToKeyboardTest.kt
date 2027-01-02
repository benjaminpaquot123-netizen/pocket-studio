package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REV-44: « Jouer ce sample au clavier » (the pad's sound across the keys of the selected track),
 * through the real view model: the pad's region, reversed if it is, becomes the track's instrument.
 */
@RunWith(RobolectricTestRunner::class)
class PadToKeyboardTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place (the host has none): every sound made gets a handle. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 0
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        // The ready sound's preview lets its note go a moment later: still into the stand-in engine.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3))
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Test
    fun thePadsRegionReversedBecomesTheTracksInstrument() {
        val vm = RhythmViewModel(app)
        // A pad without a sound: nothing to play across the keys.
        assertFalse(vm.padToKeyboard())
        // A ramp of 1000 frames on pad 0: its second half, reversed.
        val ramp = FloatArray(1000) { it / 1000f }
        var sample: PadSample? = null
        vm.viewModelScope.launch {
            val (s, prepared) = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(ramp, 1, 48_000), "Rampe") }
            vm.padSamples.register(prepared)
            sample = s
        }
        waitFor("the pad's sound on disk") { sample != null }
        val file = sample!!.file
        vm.session.edit { p -> p.copy(drums = p.drums.withSample(0, sample!!.copy(start = 0.5f, end = 1f, reverse = true))) }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(file, vm.project.value.drums.lanes[0].sample?.file)
        assertEquals(0, vm.transport.value.selectedPad)
        assertTrue(vm.padToKeyboard())
        // A ramp has no pitch: once ready, the user is told to set its note by ear.
        val noRoot = "Note d'origine introuvable : règle-la à l'oreille avec − et +."
        waitFor("the track's instrument") { vm.project.value.track(0).sampled.file != null && vm.trackSoundBusy.value == noRoot }
        val track = vm.project.value.track(0)
        assertEquals("a sampled track", 2, track.engine)
        val patch = track.sampled
        assertEquals("Rampe", patch.name)
        assertNotEquals("its own file, not the pad's whole sound", file, patch.file)
        val played = vm.padSamples.read(patch.file!!)
        val expected = FloatArray(500) { (999 - it) / 1000f }
        assertArrayEquals("the region 0.5..1, reversed", expected, played.data, 1e-4f)
    }
}
