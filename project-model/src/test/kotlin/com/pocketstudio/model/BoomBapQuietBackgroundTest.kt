package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SON-BOOMBAP B1 (Benjamin, 2026-12-05, after the v20): « on entend toujours que le son est lancé,
 * comme un léger craquement de fond ». From start to end of the boom bap, no crackle or hiss under
 * the music; when nothing plays, nothing is heard. The noise came from the old-record insert on the
 * piano loop (its crackles and its hiss run as long as the chords play, i.e. the whole song).
 */
class BoomBapQuietBackgroundTest {
    private val style = StarterWizard.style("boom_bap")!!

    private fun project(mood: StarterWizard.Mood): Project {
        val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }
        return StarterWizard.build(style, style.lines.associate { it.role to null }, mood, parts)
    }

    /** What an insert adds on its own, music or not: crackles, hiss, radio static. */
    private fun addsNoise(i: Insert): Boolean = !i.bypass && when (i.effect) {
        // Vieux vinyle: crackles (param 1) and hiss with age (param 2), mixed in by param 3.
        EffectType.VINYL -> i.params[3] > 0f && (i.params[1] > 0f || i.params[2] > 0f)
        // Talkie-walkie: static (param 2).
        EffectType.RADIO -> i.params[3] > 0f && i.params[2] > 0f
        else -> false
    }

    @Test
    fun noInsertAddsCrackleOrHiss() {
        for (mood in StarterWizard.Mood.values()) {
            val m = project(mood).mixer
            val noisy = (m.channels.flatMap { it.inserts } + m.master).filter(::addsNoise)
            assertEquals("$mood: ${noisy.map { it.effect }}", emptyList<Insert>(), noisy)
        }
    }

    @Test
    fun theRecipeAsksForNoNoisyInsert() {
        // The old-record wobble may stay (it is the boom bap colour), but only with crackles and age at 0.
        val noisy = style.effects.filter {
            it.insert == EffectType.RADIO.name ||
                (it.insert == EffectType.VINYL.name && (it.params.size < 3 || it.params[1] > 0f || it.params[2] > 0f))
        }
        assertTrue("$noisy", noisy.isEmpty())
    }

    @Test
    fun theBoomBapStillHits() {
        // B2: the kick and the snare that crack stay (the library's boom bap pair), on 1 and on 2 and 4.
        val kick = style.lines.first { it.role == StarterWizard.Role.Kick }
        val snare = style.lines.first { it.role == StarterWizard.Role.Snare }
        assertEquals('X', kick.pattern[0])
        assertEquals('X', snare.pattern[4])
        assertEquals('X', snare.pattern[12])
        assertEquals("sel_boom_bap:kick", style.kitSounds[StarterWizard.Role.Kick])
    }
}
