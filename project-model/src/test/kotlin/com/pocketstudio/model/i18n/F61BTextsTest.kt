package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Lot F61-B: SEA-27 and SONS-85 (Dutch), SONS-23 (Arabic loop words). DIALOG-116 needs code (see docs/lots/F61-B.md).
 */
class F61BTextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** SEA-27: the Morceau tab's chord sentences read naturally; « mineur » is said like the glossary says it. */
    @Test
    fun dutchChordSentencesReadNaturally() {
        I18n.lang = Lang.NL
        assertEquals("A mineur", "A " + tr("Mineure").lowercase())
        assertEquals(
            "Toonsoort: A mineur. De sporen die de akkoorden volgen, veranderen mee in alle delen.",
            tr("Tonalité : %s. Les pistes qui suivent changent avec les accords, dans toutes les parties.", "A mineur"),
        )
        val preview = tr("Tu écoutes les nouveaux accords. « Appliquer » les garde (une étape à annuler), « Annuler » remet ceux d'avant.")
        assertFalse(preview, preview.contains("ongedaan te maken"))
        assertEquals(
            "Tik op een progressie: je hoort hem meteen, over het hele nummer, voordat je hem toepast.",
            tr("Touche une progression : tu l'entends tout de suite, sur tout le morceau, avant de l'appliquer."),
        )
    }

    /** SONS-85: « Partager » is never « Delen », the plural of « deel » (a part) shown beside it. */
    @Test
    fun dutchShareIsNotThePluralOfPart() {
        I18n.lang = Lang.NL
        val share = tr("Partager")
        assertNotEquals("Delen", share)
        assertEquals(share, I18n.area(Lang.NL, "home")["Partager"])
        assertEquals(share, I18n.area(Lang.NL, "mixer")["Partager"])
    }

    /** SONS-23: no Latin « loop » left in an Arabic value outside the tutorial texts; the loop button says « تكرار ». */
    @Test
    fun arabicLoopWordsAreArabic() {
        I18n.lang = Lang.AR
        assertEquals("تكرار", tr("Boucler"))
        val latin = Regex("""(?i)loop""")
        val bad = I18n.AREAS.filterNot { it.startsWith("tuto") || it == "synth" }.flatMap { area ->
            I18n.area(Lang.AR, area).values.filter { latin.containsMatchIn(it) }.map { "$area: $it" }
        }
        assertEquals(emptyList<String>(), bad)
    }
}
