package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.model.AudioClip
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-24, V2-253: « Je touche « Volume au max » ou « À l'envers » : un mot me dit que ma prise a changé. » */
@RunWith(RobolectricTestRunner::class)
class P24MotDeLaPriseTest {
    @get:Rule
    val pristine = BenchPristineRule()

    @After
    fun tearDown() = P24Voice.close()

    private fun open(): RhythmViewModel =
        P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0), P24Voice.sung(4.0, 1.0))

    @Test
    fun theTakeAtItsLoudestIsSaid() {
        val vm = open()
        assertNull(vm.done.value)
        P24Voice.edited(vm, "« Volume au max »") { vm.normalizeAudio(0) }
        assertEquals("Ta prise est maintenant au volume le plus fort.", vm.done.value)
    }

    @Test
    fun theTakePlayedBackwardsIsSaid() {
        val vm = open()
        P24Voice.edited(vm, "« À l'envers »") { vm.reverseAudio(0) }
        assertEquals("Ta prise joue maintenant dans l'autre sens.", vm.done.value)
    }

    /** Nothing can be made louder in a silence: no word says it was. */
    @Test
    fun aSilentTakeIsNotSaidLouder() {
        val vm = P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0), Pcm(FloatArray(192_000), 1, 48_000))
        P24Voice.edited(vm, "« Volume au max »") { vm.normalizeAudio(0) }
        assertNull(vm.done.value)
    }

    /** A take (loudest point 0.5) whose volume went past what it bears comes down: it is not said at its loudest. */
    @Test
    fun aTakeTurnedDownIsNotSaidLouder() {
        val vm = open()
        vm.setAudioGain(0, 3.6f)
        P24Voice.edited(vm, "« Volume au max »") { vm.normalizeAudio(0) }
        assertEquals("Ta prise est un peu moins forte : elle ne sature plus.", vm.done.value)
    }

    /** A file already very loud (loudest point 1) also comes down a little. It did not saturate before: it is not said to « no longer » do so. */
    @Test
    fun aLoudFileTurnedDownIsNotSaidToHaveSaturated() {
        val sung = P24Voice.sung(4.0, 1.0)
        val top = sung.data.maxOf { kotlin.math.abs(it) }
        val loud = Pcm(FloatArray(sung.data.size) { sung.data[it] / top }, sung.channels, sung.sampleRate)
        val vm = P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0), loud)
        P24Voice.edited(vm, "« Volume au max »") { vm.normalizeAudio(0) }
        assertEquals("Ta prise est moins forte : elle ne sature pas.", vm.done.value)
    }
}
