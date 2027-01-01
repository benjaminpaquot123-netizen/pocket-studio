package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The small mistakes of the tutorials and of two messages. */
class P68PhrasesTest {
    /** S-tuto3-1: « Allemand : les onze phrases « Tippe auf „Kopieren“ … » sont correctes. » No second verb after « Tippe auf „Kopieren“ ». */
    @Test
    fun theGermanCopySentencesHaveOneVerb() {
        val twoVerbs = Regex("Tippe auf „Kopieren“ (?!und )\\p{Ll}+t ")
        P68Zones.none("two verbs", P68Zones.refused(Lang.DE) { _, _, said -> twoVerbs.containsMatchIn(said) })
    }

    /** S-tuto5-5: « Japonais et coréen : « famille » et « toucher » se disent avec les mêmes mots dans le tuto et la bibliothèque. » */
    @Test
    fun theJapaneseAndKoreanFamilyIsTheLibrarys() {
        val family = "Touche une famille pour ne voir que ses styles."
        assertTrue(I18n.table(Lang.JA).getValue(family), "ファミリー" in I18n.table(Lang.JA).getValue(family))
        assertTrue(I18n.table(Lang.KO).getValue(family), "종류" in I18n.table(Lang.KO).getValue(family))
        P68Zones.none("« タッチ » in the tour", P68Zones.refused(Lang.JA) { zone, _, said -> zone == "tuto_rep5" && "タッチ" in said })
    }

    /** N-47b-1: « « Toccalo di nuovo dopo » en italien, aucun mot anglais en hindi. » */
    @Test
    fun theDropMessageReadsWellInItalianAndHindi() {
        val fr = "Le Drop arrive : ce bruit ne part pas. Retouche-le après."
        assertTrue(I18n.table(Lang.IT).getValue(fr), I18n.table(Lang.IT).getValue(fr).endsWith("Toccalo di nuovo dopo."))
        assertFalse(I18n.table(Lang.HI).getValue(fr), Regex("[A-Za-z]").containsMatchIn(I18n.table(Lang.HI).getValue(fr)))
    }

    /** N-tuto-3-1: « pas de « %16 swing » répété, « de chaque couplet » est bien accordé ». Hindi's oblique before a postposition is « मुखड़े ». */
    @Test
    fun theTurkishSwingAndTheHindiChorusReadWell() {
        P68Zones.none("tr", P68Zones.refused(Lang.TR) { zone, _, said -> zone.startsWith("tuto") && "%16 swing" in said })
        val direct = Regex("मुखड़ा[”\"]? (से|में|के|को|पर|की|का|ने|तक)(?!\\p{L}|\\p{M})")
        P68Zones.none("hi", P68Zones.refused(Lang.HI) { zone, _, said -> zone.startsWith("tuto_") && direct.containsMatchIn(said) })
    }

    /**
     * The fresh review's findings. N-tuto-3-1: « « de chaque couplet » est bien accordé »: the verse and the chorus take the
     * oblique (« अंतरे », « मुखड़े ») before a postposition, « वाला » too. S-mots-2, « les mêmes partout »: the Mode simple's
     * « Fill » and « Fills » are one word in Arabic, and the intro's nappe is named like every other one.
     */
    @Test
    fun theHindiVerseAndTheArabicFillReadWell() {
        val direct = Regex("(अंतरा|मुखड़ा)[”\"]? (से|में|के|को|पर|की|का|ने|तक|वाला|वाले|वाली)(?!\\p{L}|\\p{M})")
        P68Zones.none("hi", P68Zones.refused(Lang.HI) { zone, _, said -> zone.startsWith("tuto_") && direct.containsMatchIn(said) })
        val simple = I18n.area(Lang.AR, "mots_simples")
        assertEquals("حشوة طبول", simple["Fill"])
        assertEquals("حشوات طبول", simple["Fills"])
        assertEquals("الخلفية الهادئة للمقدمة", I18n.table(Lang.AR)["La nappe d'intro"])
    }

    /** S-91-13: « En turc, « Canaux sans piste libre » dit bien le mot « piste ». » A track is « kanal » in Turkish here. */
    @Test
    fun theTurkishChannelsLackAFreeTrack() =
        assertEquals("Boş kanal bulunamayan MIDI kanalları: %d.", I18n.table(Lang.TR)["Canaux sans piste libre : %d."])
}
