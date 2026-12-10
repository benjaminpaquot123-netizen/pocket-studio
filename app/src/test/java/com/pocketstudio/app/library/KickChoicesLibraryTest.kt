package com.pocketstudio.app.library

import com.pocketstudio.model.KickChoices
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StarterWizard.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot KICK-3: the kicks offered for a style follow Benjamin's sort (docs/audits/ultra/kick-tri/CHOIX.md). */
class KickChoicesLibraryTest {
    /** Every pack the sort names, each with its chosen and refused files, a plain kick and an 808. */
    private val installed: List<PackManifest> = run {
        val refs = (KickChoices.TUTO.values + KickChoices.REFUSED.values.flatten()).filter { it != KickChoices.STUDIO }
        val ids = (refs.map { it.substringBefore(':') } + StarterWizard.STYLES.map { it.id }).toSet()
        ids.map { id ->
            val mine = refs.filter { it.startsWith("$id:") }.map { PackSound(it.substringAfter(':'), "kick", it) }
            PackManifest(id, id, sounds = listOf(PackSound("a_kick.flac", "kick", "A"), PackSound("b.flac", "808", "B"), PackSound("c808.flac", "kick", "C")) + mine)
        }
    }

    private fun options(styleId: String?) = soundCategories(Role.Kick, styleId, installed).flatMap { it.options }

    /** K3-1: « Je cherche un kick dans n'importe quel style : jamais de 808. » */
    @Test
    fun no808IsEverOfferedAsAKick() {
        for (id in StarterWizard.STYLES.map { it.id } + listOf<String?>(null)) {
            val refs = options(id).map { it.ref }
            // The second kick's pad is the 808 in a style with an 808 (elsewhere a plain kick, industrial techno's own).
            val has808Pad = id in com.pocketstudio.model.StudioDrums.BASS_808
            assertTrue("$id: ${refs.filterIsInstance<SoundRef.Kit>()}", !has808Pad || refs.none { it is SoundRef.Kit && it.voice == KickChoices.KIT_808_VOICE })
            assertTrue("$id", refs.filterIsInstance<SoundRef.Pack>().none { KickChoices.is808(it.sound) })
        }
        // The 808's own line keeps its 808s.
        val trap = soundCategories(Role.Bass808, "trap", installed).flatMap { it.options }
        assertTrue(trap.any { val r = it.ref; r is SoundRef.Pack && r.sound.kind == "808" })
    }

    /** K3-2: the refused kicks are no longer offered for their style. */
    @Test
    fun refusedKicksAreNotOffered() {
        for ((id, refused) in KickChoices.REFUSED) {
            val packs = options(id).map { it.ref }.filterIsInstance<SoundRef.Pack>().map { "${it.packId}:${it.sound.file}" }
            assertTrue("$id: $packs", packs.none { it in refused })
        }
    }

    /** K3-3: the style's chosen kick is the first one offered. */
    @Test
    fun theChosenKickComesFirst() {
        for ((id, ref) in KickChoices.TUTO) {
            val first = options(id).first().ref
            val voice = StarterWizard.style(id)!!.lines.first { it.role == Role.Kick }.voice ?: 0
            if (ref == KickChoices.STUDIO) assertEquals(id, SoundRef.Kit(voice), first)
            else assertEquals(id, ref, (first as SoundRef.Pack).let { "${it.packId}:${it.sound.file}" })
        }
    }
}
