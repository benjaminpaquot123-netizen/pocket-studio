package com.pocketstudio.app.library

import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Test

class SoundCategoriesTest {
    private val afro = StarterWizard.style("afro_house")!!

    private fun packFor(style: StarterWizard.Style) =
        PackManifest(style.id, "Pack", sounds = listOf(PackSound("hat.wav", "hat", "Hat"), PackSound("perc.wav", "perc", "Perc"), PackSound("kick.wav", "kick", "Kick")))

    @Test
    fun aLineThatAsksForAKitVoiceKeepsItWithThePackDownloaded() {
        val installed = listOf(packFor(afro))
        afro.lines.filter { it.voice != null }.forEach { line ->
            val first = soundCategories(line.role, afro.id, installed).first()
            assertEquals(line.role.toString(), KIT_CATEGORY, first.id)
            assertEquals(line.voice, (first.options.first().ref as SoundRef.Kit).voice)
        }
    }

    /**
     * Lot KICK-3 (K3-3) replaces the old « afro house's kick takes its pack first »: Benjamin chose afro house's
     * studio kick, so the kit comes first for its kick; a line without a kit voice whose style has no such choice
     * (dnb's kick, a pack file) still takes the pack first.
     */
    @Test
    fun aLineWithoutAKitVoiceStillTakesThePackFirst() {
        val installed = listOf(packFor(afro))
        val kick = afro.lines.first { it.voice == null && it.role.id == "kick" }
        assertEquals(KIT_CATEGORY, soundCategories(kick.role, afro.id, installed).first().id)
        val dnb = StarterWizard.style("dnb")!!
        assertEquals("pack:" + dnb.id, soundCategories(kick.role, dnb.id, listOf(packFor(dnb))).first().id)
    }

    @Test
    fun aNamedSoundOfAnotherKindDoesNotCrashTheList() {
        // The style names, for its hat, a file of a pack that has no hat (a loop): the list still opens, kit and packs.
        val loops = PackManifest("loops", "Loops", sounds = listOf(PackSound("groove.wav", "loop", "Groove")))
        val hat = afro.lines.first { it.role.id == "hat" }.role
        val style = afro.copy(kitSounds = mapOf(hat to "loops:groove.wav"))
        val list = soundCategoriesOf(hat, style, listOf(loops, packFor(afro)))
        assertEquals(true, list.any { it.id == KIT_CATEGORY })
    }
}
