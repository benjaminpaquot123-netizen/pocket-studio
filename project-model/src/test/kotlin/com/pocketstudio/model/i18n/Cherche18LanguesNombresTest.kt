package com.pocketstudio.model.i18n

import com.pocketstudio.model.Project
import com.pocketstudio.model.guide.GuideAnalyzer
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Searcher round 18, zone « langues »: numbers said in the Guide. Red on purpose (nothing repaired here):
 * docs/audits/ultra/cherche-18/langues.md.
 */
class Cherche18LanguesNombresTest {
    private val phone: Locale = Locale.getDefault()

    @After
    fun back() {
        Locale.setDefault(phone)
        I18n.lang = Lang.FR
    }

    /** One track: « 1 piste », never « 1 pistes ». */
    @Test
    fun theGuideHeaderSaysOneTrackInTheSingular() {
        val full = Project()
        val one = full.copy(tracks = full.tracks.take(1), audioTracks = emptyList())
        val header = GuideAnalyzer.analyze(one).header
        println("C18 header: $header")
        assertFalse(header, Regex("(^|\\D)1 pistes").containsMatchIn(header))
    }

    /** The app speaks French, the phone Egyptian Arabic: one set of digits in one line. */
    @Test
    fun theGuideHeaderKeepsOneSetOfDigitsOnAnArabicPhone() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        val shown = Lang.entries.associateWith { l -> I18n.lang = l; GuideAnalyzer.analyze(Project()).header }
        println("C18 ar-EG: ${shown[Lang.FR]} / ${shown[Lang.AR]}")
        val mixed = shown.filterValues { t -> t.any { it in '\u0660'..'\u0669' } }
        assertTrue("Arabic-Indic digits beside Latin ones: ${mixed.values.take(2)}", mixed.isEmpty())
    }
}
