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

/** C18T-89 (C18-rythme-151): a kept sound comes back with its own effects, or with none. */
@RunWith(RobolectricTestRunner::class)
class C18t89KeptFxTest {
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

    private fun strip() = vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(0)]

    /** A compressor and a send on the first track's strip, or nothing at all. */
    private fun effects(on: Boolean) = vm.session.edit { p ->
        val at = InstrumentTrack.mixerChannel(0)
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            if (i != at) c
            else if (on) c.copy(inserts = listOf(Insert(EffectType.COMPRESSOR.ordinal, EffectType.COMPRESSOR.defaults)) + c.inserts.drop(1), sends = listOf(0.3f, 0f))
            else Channel(volume = c.volume, pan = c.pan)
        })).sanitized()
    }

    private fun synthKept(name: String) = vm.applySynthFavorite(vm.favorites.value.synth.indexOfFirst { it.name == name }, confirmed = true)
    private fun plaitsKept(name: String) = vm.applyPlaitsFavorite(vm.favorites.value.plaits.indexOfFirst { it.name == name }, confirmed = true)

    /** « Sec » kept without effects, « Ma basse » with some. */
    private fun twoKeptSynths() {
        effects(false)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.77f)
        vm.saveSynthFavorite("Sec")
        assertEquals("Sec", vm.keptSynthName(0))
        effects(true)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.21f)
        vm.saveSynthFavorite("Ma basse")
        assertEquals("Ma basse", vm.keptSynthName(0))
    }

    /** Control: from « Sec » to « Ma basse », the sound comes with its effects and is recognised. */
    @Test
    fun control_aKeptSoundWithEffectsReplacesOneWithout() {
        twoKeptSynths()
        effects(false)
        synthKept("Sec")
        assertEquals("Sec", vm.keptSynthName(0))
        synthKept("Ma basse")
        assertEquals("Ma basse", vm.keptSynthName(0))
    }

    /** From « Ma basse » to « Sec »: the effects « Ma basse » brought go with it. */
    @Test
    fun aKeptSoundWithoutEffectsDoesNotKeepTheLastOnes() {
        twoKeptSynths()
        effects(false)
        synthKept("Ma basse")
        synthKept("Sec")
        assertNull("« Sec » plays with the effects of « Ma basse »", strip().keptFx())
        assertEquals("Sec", vm.keptSynthName(0))
    }

    @Test
    fun aKeptPlaitsSoundWithoutEffectsDoesNotKeepTheLastOnes() {
        vm.selectSynthEngine(1)
        effects(false)
        vm.applyPlaits(SoundLibrary.PLAITS[0].sound)
        vm.savePlaitsFavorite("Sec")
        effects(true)
        vm.applyPlaits(SoundLibrary.PLAITS[3].sound)
        vm.savePlaitsFavorite("Ma basse")
        effects(false)
        plaitsKept("Ma basse")
        plaitsKept("Sec")
        assertNull("« Sec » plays with the effects of « Ma basse »", strip().keptFx())
        assertEquals("Sec", vm.keptPlaitsName(0))
    }
}
