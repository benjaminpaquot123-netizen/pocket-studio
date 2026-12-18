package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot TEXTES-IT-PL-TR: SEA-27 (Dutch chord sentences) and LP-69 (Polish tab count). */
class TextesItPlTrTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** SEA-27: the Morceau tab's chord sentences read naturally; « mineur » is said like the glossary says it. */
    @Test
    fun dutchChordSentencesReadNaturally() {
        I18n.lang = Lang.NL
        assertEquals(
            "Toonsoort: A mineur. De sporen die de akkoorden volgen, veranderen mee in alle delen.",
            tr("Tonalité : %s. Les pistes qui suivent changent avec les accords, dans toutes les parties.", "A mineur"),
        )
        assertEquals(
            "Je hoort de nieuwe akkoorden. “Toepassen” bewaart ze (je kunt het in één stap ongedaan maken), “Annuleren” zet de oude terug.",
            tr("Tu écoutes les nouveaux accords. « Appliquer » les garde (une étape à annuler), « Annuler » remet ceux d'avant."),
        )
        assertEquals(
            "Tik op een progressie: je hoort hem meteen, over het hele nummer, voordat je hem toepast.",
            tr("Touche une progression : tu l'entends tout de suite, sur tout le morceau, avant de l'appliquer."),
        )
    }

    /** LP-69: the simple-mode blurb says « 5 zakładek » (tabs), not « 5 kart ». */
    @Test
    fun polishTabsCount() {
        I18n.lang = Lang.PL
        val blurb = tr("Pour débuter : %d onglets, de gros boutons et des mots de tous les jours.", 5)
        assertTrue(blurb, blurb.contains("5 zakładek"))
    }
}
