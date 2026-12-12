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

    private fun suggestable(ref: SoundRef, styleId: String?) = when (ref) {
        is SoundRef.Kit -> !KickChoices.kitVoiceIs808(styleId, ref.voice)
        is SoundRef.Pack -> !KickChoices.is808(ref.sound) && !KickChoices.refused(styleId, ref.packId, ref.sound.file)
        else -> true
    }

    /**
     * K3-1 and K3-2 (rewritten fiche): « Dans un tuto ou une suggestion de style : jamais de 808 comme kick. »
     * The kick the style suggests (the first one offered, the assistant's default) is never an 808 nor a kick
     * Benjamin refused, whatever packs are downloaded; the library keeps them, after the others, to pick by hand.
     * Replaces no808IsEverOfferedAsAKick and refusedKicksAreNotOffered (first KICK-3 fiche: kept out of the library).
     */
    @Test
    fun theSuggestedKickIsNeverAn808NorARefusedOne() {
        // Without the chosen file's pack: the suggestion falls back on the other packs.
        val partial = installed.map { m -> m.copy(sounds = m.sounds.filter { s -> KickChoices.TUTO.values.none { it == "${m.id}:${s.file}" } }) }
        for (packs in listOf(installed, partial)) for (id in StarterWizard.STYLES.map { it.id } + listOf<String?>(null)) {
            val categories = soundCategories(Role.Kick, id, packs)
            assertTrue("$id: ${categories.first().options.first()}", suggestable(categories.first().options.first().ref, id))
            // Within each shelf, the suggestable kicks come before the others.
            for (c in categories) {
                val flags = c.options.map { suggestable(it.ref, id) }
                assertEquals("$id ${c.id}", flags.sortedDescending(), flags)
            }
        }
    }

    /** The library keeps the pack 808s and the refused kicks (Benjamin: « la librairie garde tout »). */
    @Test
    fun theLibraryKeepsPack808sAndRefusedKicks() {
        for ((id, refused) in KickChoices.REFUSED) {
            val packs = options(id).map { it.ref }.filterIsInstance<SoundRef.Pack>().map { "${it.packId}:${it.sound.file}" }
            assertTrue("$id: $packs", packs.containsAll(refused))
        }
        for (id in StarterWizard.STYLES.map { it.id } + listOf<String?>(null)) {
            assertTrue("$id", options(id).map { it.ref }.filterIsInstance<SoundRef.Pack>().any { KickChoices.is808(it.sound) })
        }
        // The 808's own line keeps its 808s.
        val trap = soundCategories(Role.Bass808, "trap", installed).flatMap { it.options }
        assertTrue(trap.any { val r = it.ref; r is SoundRef.Pack && r.sound.kind == "808" })
    }

    /**
     * K3-5: « Je parcours les kicks de la librairie : aucune 808 fabriquée par l'appli. » The 808 pad of a style
     * with an 808 (« Kick 2 » turned 808) is never on a kick shelf, « Autres sons du kit » included.
     */
    @Test
    fun noAppMade808IsOnAKickShelf() {
        for (id in StarterWizard.STYLES.map { it.id } + listOf<String?>(null)) {
            val kits = libraryChoices(Role.Kick.id, installed, id).flatMap { it.options }.map { it.ref }.filterIsInstance<SoundRef.Kit>()
            assertTrue("$id: $kits", kits.none { KickChoices.kitVoiceIs808(id, it.voice) })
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
