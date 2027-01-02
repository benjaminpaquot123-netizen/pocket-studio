package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82ChosenSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var played = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @Before
    fun open() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        while (vm.favorites.value.plaits.isNotEmpty()) vm.deletePlaitsFavorite(0)
        idle(300)
    }

    @After
    fun tearDown() {
        idle(3_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun piano(engine: Int) {
        vm.selectSynthEngine(engine)
        vm.selectInstrument(InstrumentChoice(0, 0, "Piano"))
        assertEquals("Piano", vm.project.value.track(0).instrument?.name)
    }

    /** Control: a synth sound chosen on a track that plays a bank's piano takes its place. */
    @Test
    fun control_aSynthSoundTakesThePianosPlace() {
        piano(0)
        vm.applySynthPreset(SoundLibrary.SYNTH[0].sound, name = SoundLibrary.SYNTH[0].name)
        assertNull(vm.project.value.track(0).instrument)
    }

    /** « Changer le son » on a Plaits track that plays a bank's piano: the sound touched must be the one heard. */
    @Test
    fun aPlaitsSoundTakesThePianosPlace() {
        piano(1)
        vm.applyPlaits(SoundLibrary.PLAITS[0].sound, name = SoundLibrary.PLAITS[0].name)
        assertNull("the piano still plays", vm.project.value.track(0).instrument)
    }
}
