package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot RESTES-4, SONS-37 (rest): « Quand je vois Legato ou Humaniser, une étiquette me dit ce qu'ils font », in every
 * language. The piano roll shows « Legato (notes liées) » and « Humaniser (temps moins raide) » (PianoRoll.kt,
 * AideSynth1RollLabelsTest); each language says more than the bare word, in its own words.
 */
class Restes4Sons37LabelsTest {
    @After fun back() { I18n.lang = Lang.FR }

    @Test
    fun legatoAndHumanizeSayWhatTheyDoInEveryLanguage() {
        val bad = mutableListOf<String>()
        for (lang in Lang.entries) {
            I18n.lang = lang
            for (label in listOf("Legato (notes liées)", "Humaniser (temps moins raide)")) {
                val shown = tr(label)
                val translated = lang == Lang.FR || shown != label
                // The word, then what it does between brackets (Japanese and Chinese use their own brackets).
                val explained = Regex("""^\S.*[(（]\S.+[)）]$""").matches(shown)
                if (!translated || !explained) bad += "${lang.code}: « $shown »"

            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
