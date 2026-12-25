package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot F34: what the starter wizard announces is what the song holds, in every language. */
class F34WizardTest {

    private fun <T> inLang(lang: Lang, block: () -> T): T {
        val before = I18n.lang
        return try {
            I18n.lang = lang
            block()
        } finally {
            I18n.lang = before
        }
    }

    /** DIALOG-124: in Arabic, the list of sections (« Intro، Couplet و Refrain ») uses the Arabic comma. */
    @Test
    fun arabicSectionListsUseTheArabicComma() {
        val style = StarterWizard.STYLES.first { it.id == "acid_techno" }
        val plan = StarterWizard.planFor(style, style.lines.filter { !it.off }.map { it.role }.toSet(), StarterWizard.defaultParts(style), acid = true)
        val ar = inLang(Lang.AR) { plan.sections(setOf(0, 1, 2)) }
        assertFalse(ar, ar.contains(", "))
        assertTrue(ar, ar.contains("، "))
        val fr = inLang(Lang.FR) { plan.sections(setOf(0, 1, 2)) }
        assertTrue(fr, fr.contains(", "))
    }

    /** DIALOG-126: the summary announces each part under the name its track gets in the song (never « Nappe / accords »). */
    @Test
    fun theSummaryAnnouncesTheNamesOfTheSongsTracks() {
        val bad = ArrayList<String>()
        for (style in StarterWizard.STYLES) {
            val parts = StarterWizard.defaultParts(style)
            if (parts.isEmpty()) continue
            val song = DropVariationTest.song(style)
            val tracks = song.instrumentTracks.map { it.name }
            for (part in parts) {
                val sound = StarterWizard.soundsFor(part, style).first()
                val name = StarterWizard.partName(part, sound, style)
                // An 808 style's bass has no track: it plays on the « Basse 808 » pad, and is announced so.
                val where = if (part == StarterWizard.Part.Bass && StudioDrums.bassOn808(style, sound)) listOf(StarterWizard.Role.Bass808.title) else tracks
                if (name !in where) bad += "${style.id}: $name not in $where"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * LP-78 (guard, not reproduced in the song): the effects acid techno's recipe announces are in its song,
     * the 303's and the kick's crunch (dirt), the 303's echo, and the pump (on the Musique bus, which ducks the 303 under the kick).
     */
    @Test
    fun acidTechnosAnnouncedEffectsAreInItsSong() {
        val style = StarterWizard.STYLES.first { it.id == "acid_techno" }
        val mixer = DropVariationTest.song(style).mixer
        val acid = mixer.channels[1]
        val kick = mixer.channels[Mixer.padChannel(StarterWizard.Role.Kick.lane)]
        assertTrue("303 dirt ${acid.macros}", acid.macros[1] >= 0.4f)
        assertTrue("kick dirt ${kick.macros}", kick.macros[1] >= 0.4f)
        assertTrue("303 echo", acid.sends[1] > 0f || acid.inserts.any { !it.bypass && it.type == EffectType.PING_PONG.ordinal })
        val bus = mixer.musicBus
        assertTrue("pump $bus", bus != null && 1 in bus.members && bus.depth > 0f)
    }
}
