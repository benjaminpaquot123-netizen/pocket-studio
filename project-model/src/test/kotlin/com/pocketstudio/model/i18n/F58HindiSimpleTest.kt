package com.pocketstudio.model.i18n

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F58, SEA-29: in Hindi, Mode simple, the song screen and its lists said « अनडू », « ऑप्शन », « वॉल्यूम », « म्यूट »,
 * « कैंसल », « बैंक », « लूप में सुनो » and « off-beat »: English written in Devanagari (or left in Latin letters), which a
 * Hindi reader who does not speak English cannot read. Every text outside the courses (the tuto is its own lot), as the
 * Mode simple shows it, uses the everyday Hindi word instead.
 */
class F58HindiSimpleTest {
    private val transliterated = Regex("अनडू|रीडू|अनम्यूट|कैंसल|ऑप्शन|वॉल्यूम|म्यूट|बैंक|लूप में सुन|(?i)off-beats?")

    @Test
    fun hindiSimpleModeSaysTheseWordsInEverydayHindi() {
        val left = ArrayList<String>()
        for (area in I18n.AREAS.filterNot { it.startsWith("tuto") || it == "plurals" }) {
            for ((key, value) in I18n.area(Lang.HI, area)) {
                val shown = EverydayWords.apply(Lang.HI, value)
                transliterated.find(shown)?.let { left += "$area: « ${it.value} » in « ${shown.take(80)} » ($key)" }
            }
        }
        assertTrue("${left.size} texts:\n" + left.take(60).joinToString("\n"), left.isEmpty())
    }
}
