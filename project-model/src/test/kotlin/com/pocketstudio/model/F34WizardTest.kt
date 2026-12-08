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
                val name = StarterWizard.partName(part, StarterWizard.soundsFor(part, style).first(), style)
                if (name !in tracks) bad += "${style.id}: $name not in $tracks"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
