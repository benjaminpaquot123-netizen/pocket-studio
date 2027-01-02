package com.pocketstudio.app.sounds

import com.pocketstudio.model.SynthPatch
import com.pocketstudio.ui.WaveShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-06, V2-180: « Je garde un son à l'onde mélangée : sa carte annonce la même onde que le bouton Onde. » */
class P06OndeTest {
    /** The « Onde » button lit for [wave]: the closest of its three (SynthScreen's ChoiceRow). */
    private fun button(wave: Float) = WaveShape.ofSynth(listOf(0f, 0.5f, 1f).minBy { kotlin.math.abs(it - wave) })

    @Test
    fun theCardSaysTheWaveTheButtonShows() {
        for (i in 0..100) {
            val wave = i / 100f
            val patch = SynthPatch().with(SynthPatch.OSC1_WAVE, wave)
            val lit = button(patch.get(SynthPatch.OSC1_WAVE))
            assertEquals("drawn at $wave", lit, SoundLooks.waveOf(patch))
            assertTrue("the Pro card at $wave: ${SoundLooks.describe(patch)}", SoundLooks.describe(patch).startsWith(SoundLooks.waveWord(lit)))
            assertTrue("the Mode simple card at $wave: ${SoundLooks.describePlain(patch)}", SoundLooks.describePlain(patch).startsWith(SoundLooks.waveWord(lit, plain = true)))
        }
    }
}
