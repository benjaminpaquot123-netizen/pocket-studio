package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Benjamin's choices on the M2 listening page (docs/sons/melodies/CHOIX.md, 2026-12-03): a new song of
 * trap, phonk, grime or reggaeton plays the melody sound he kept, with every pack on the phone too.
 */
class MelodyChoicesM2Test {
    private fun style(id: String) = StarterWizard.style(id)!!

    /** A pack per id a style names, with one sound of every kind a melody can take (as SonReelTest). */
    private val packs = StarterWizard.STYLES.flatMap { it.packs }.distinct().map { id ->
        PackManifest(id, id, sounds = listOf("lead", "pluck", "stab", "keys", "flute", "vocal").map { PackSound("${it}_01.flac", it, "$it 1") })
    }

    private fun leadOf(id: String, installed: List<PackManifest>) = StarterWizard.soundsFor(StarterWizard.Part.Lead, style(id), installed).first()

    @Test
    fun theKeptMelodySoundsPlay() {
        val kept = mapOf("trap" to "Basse pincée", "phonk" to "Voix robot", "grime" to "Supersaw", "reggaeton" to "Arpège")
        for ((id, sound) in kept) {
            assertEquals(id, sound, style(id).melody.lead)
            // No pack, instrument or kit voice takes the melody's place once the packs are there.
            assertNull(id, style(id).melody.packSounds[StarterWizard.Part.Lead])
            for (installed in listOf(emptyList(), packs)) {
                val first = leadOf(id, installed)
                assertEquals(id, sound, first.name.removeSuffix(" (Plaits)"))
                assertTrue(id, first.sampled == null && first.kitVoice == null && first.multi == null)
            }
        }
    }

    @Test
    fun theKeptMelodyEffectsAreTheProposalsOwn() {
        // grime B: the supersaw in a small room with a short delay; reggaeton B: the ping-pong pluck.
        val grime = style("grime").effects.filter { it.target == "lead" }
        assertEquals(listOf(StarterWizard.StyleFx("lead", preset = "small_room", delay = 0.2f)), grime)
        val reggaeton = style("reggaeton").effects.filter { it.target == "lead" }
        assertEquals(listOf(StarterWizard.StyleFx("lead", preset = "pluck_pingpong")), reggaeton)
    }
}
