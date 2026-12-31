package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** C18T-57B, C18-live-99 (from CHERCHE-18): a drum pad's sound put on a live pad. */
@RunWith(RobolectricTestRunner::class)
class C18t57bDrumPadOnLivePadTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var last: RhythmViewModel? = null

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Silent()
    }

    @After
    fun quiet() {
        last?.playingForTest = false
        last?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    /** A drum pad set lower, backwards and softer: its sound on a live pad is the one heard on the drum pad. */
    @Test
    fun aDrumPadPutOnALivePadKeepsItsSettings() {
        val vm = RhythmViewModel(app)
        last = vm
        vm.session.edit { it.copy(drums = it.drums.withSample(0, PadSample("k.wav", "Kick", pitch = -5f, reverse = true, gain = 0.5f))) }
        vm.liveFromDrumPad(0, 0)
        val clip = vm.project.value.live.at(0)!!
        assertEquals("semitones, backwards, volume", Triple(-5, true, 0.5f), Triple(clip.pitch, clip.reverse, clip.gain))
    }

    /** Witness: one left as it came is the same on both. */
    @Test
    fun aPlainDrumPadIsTheSameOnALivePad() {
        val vm = RhythmViewModel(app)
        last = vm
        vm.session.edit { it.copy(drums = it.drums.withSample(0, PadSample("k.wav", "Kick"))) }
        vm.liveFromDrumPad(0, 0)
        val clip = vm.project.value.live.at(0)!!
        assertEquals(Triple(0, false, 1f), Triple(clip.pitch, clip.reverse, clip.gain))
    }
}
