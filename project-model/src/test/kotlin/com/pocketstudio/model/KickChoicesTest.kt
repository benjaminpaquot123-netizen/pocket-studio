package com.pocketstudio.model

import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Lot KICK-3: Benjamin's sort of the kicks (docs/audits/ultra/kick-tri/CHOIX.md). */
class KickChoicesTest {
    /** Every pack a style could take its kick from, each with the chosen file, a refused one, a plain kick and an 808. */
    private fun installed(styleId: String): List<PackManifest> {
        val style = StarterWizard.style(styleId)!!
        val ids = (style.kit.values + style.id + listOfNotNull(KickChoices.tutoPack(styleId)?.substringBefore(':')) +
            KickChoices.REFUSED.values.flatten().map { it.substringBefore(':') }).toSet()
        val files = (KickChoices.TUTO.values + KickChoices.REFUSED.values.flatten()).filter { it != KickChoices.STUDIO }
        return ids.map { id ->
            val mine = files.filter { it.startsWith("$id:") }.map { PackSound(it.substringAfter(':'), "kick", it) }
            PackManifest(id, id, sounds = listOf(PackSound("a_kick.flac", "kick", "Kick A"), PackSound("b808.flac", "808", "808 B")) + mine)
        }
    }

    /** K3-3: « Je lance le tuto de tel style : le kick du pad est celui que j'ai choisi. » */
    @Test
    fun theTutorialKickIsBenjaminsChoice() {
        assertEquals(StarterWizard.STYLES.map { it.id }.toSet(), KickChoices.TUTO.keys)
        for (style in StarterWizard.STYLES) {
            val t = TutoTarget.of(style.id) ?: continue
            val lane = style.lines.firstOrNull { it.role == StarterWizard.Role.Kick }?.voice ?: StarterWizard.Role.Kick.lane
            val pad = TutoKit.sounds(t, installed(style.id))[lane]
            val want = KickChoices.tutoPack(style.id)
            if (want == null) assertNull("${style.id}: studio kick expected, got $pad", pad)
            else assertEquals(style.id, want, pad?.let { "${it.first}:${it.second.file}" })
        }
    }

    /** K3-3: the chosen pack is among those the tutorial downloads. */
    @Test
    fun theTutorialDownloadsTheChosenKicksPack() {
        for ((id, ref) in KickChoices.TUTO) {
            val pack = KickChoices.tutoPack(id) ?: continue
            val t = TutoTarget.of(id) ?: continue
            val index = installed(id).map { PackEntry(it.id, it.id, "${it.id}.zip", "0".repeat(64), 1) }
            assertNotNull("$id: $ref", TutoKit.packs(t, index).firstOrNull { it.id == pack.substringBefore(':') })
        }
    }

    /** K3-2 (n°4): detroit's free recorded kick was refused: detroit plays its studio kick. */
    @Test
    fun detroitsRefusedFreeKickIsGone() {
        assertFalse(StudioDrums.FREE_KICKS.containsKey("detroit"))
    }

    /** K3-1, K3-2: no 808 and no refused file is a kick choice. */
    @Test
    fun refusedAnd808AreRecognised() {
        assert(KickChoices.is808(PackSound("x.flac", "808", "x")))
        assert(KickChoices.is808(PackSound("808_b808_01.flac", "kick", "x")))
        assertFalse(KickChoices.is808(PackSound("kick_01.flac", "kick", "x")))
        assert(KickChoices.refused("reggaeton", "reggaeton", "kick_01.flac"))
        assertFalse(KickChoices.refused("dnb", "reggaeton", "kick_01.flac"))
    }
}
