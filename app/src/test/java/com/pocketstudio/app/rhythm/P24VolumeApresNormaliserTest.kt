package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.model.AudioClip
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-24, C18-rythme-374: « Je normalise ma voix puis je monte son volume : elle ne sature pas. » The volume asked is kept, and the saturation is said. */
@RunWith(RobolectricTestRunner::class)
class P24VolumeApresNormaliserTest {
    @get:Rule
    val pristine = BenchPristineRule()

    @After
    fun tearDown() = P24Voice.close()

    private fun open(voice: Pcm = P24Voice.sung(4.0, 1.0)): RhythmViewModel =
        P24Voice.open(AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0), voice)

    @Test
    fun aVoiceNormalisedThenTurnedUpSaysItSaturates() {
        val vm = open()
        P24Voice.edited(vm, "« Normaliser »") { vm.normalizeAudio(0) }
        vm.dismissNotice()
        vm.setAudioGain(0, 1.4f)
        assertNull("under +3 dB: nothing to say", vm.notice.value)
        vm.setAudioGain(0, 2.2f)
        assertEquals("the volume asked is kept", 2.2f, P24Voice.clip(vm).gain, 0f)
        assertTrue("« ${vm.notice.value} »", "sature" in vm.notice.value.orEmpty())
        // Said once, not at every step of the finger.
        vm.dismissNotice()
        vm.setAudioGain(0, 2.5f)
        assertNull(vm.notice.value)
    }

    /** A voice's loudest point is as often under the line as over it. */
    @Test
    fun aVoiceLoudestUnderTheLineSaysItSaturatesToo() {
        val vm = open(P24Voice.sung(4.0, 1.0).let { v -> Pcm(FloatArray(v.data.size) { -v.data[it] }, v.channels, v.sampleRate) })
        P24Voice.edited(vm, "« Normaliser »") { vm.normalizeAudio(0) }
        vm.dismissNotice()
        vm.setAudioGain(0, 2.2f)
        assertTrue("« ${vm.notice.value} »", "sature" in vm.notice.value.orEmpty())
    }

    @Test
    fun control_aQuietVoiceTurnedUpSaysNothing() {
        val vm = open()
        vm.setAudioGain(0, 2.6f)
        assertNull(vm.notice.value)
    }
}
