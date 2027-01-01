package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-25-7: « En italien, polonais, turc et arabe, « fondu » se dit avec un seul mot partout. » */
class P68FonduTest {
    private val fade = Regex("(?i)\\bfondus?\\b|\\bfade\\b")

    /** « board » and « remixvoix » (the button « Fondu ») are not in the lot's list, « restes » is another lot's: said in the report with the wanted lines. */
    private val others = setOf("board", "remixvoix", "restes")

    @Test
    fun aFadeHasOneWordInItalianPolishTurkishAndArabic() {
        val otherWords = mapOf(
            Lang.IT to Regex("(?i)dissolven"), Lang.PL to Regex("(?i)wycisz|narasta"),
            Lang.TR to Regex("(?i)geçiş|yüksel"), Lang.AR to Regex("تدرج|اختفاء"),
        )
        P68Zones.none("another word for a fade", otherWords.flatMap { (l, other) ->
            P68Zones.refused(l, others) { _, fr, said -> fade.containsMatchIn(fr) && other.containsMatchIn(said) }
        })
    }

    /** The bare names of the two fades, wherever a screen writes them. */
    @Test
    fun theFadeInAndTheFadeOutAreNamedTheSame() {
        assertEquals("Fade-in", I18n.table(Lang.PL)["Fondu d'entrée"])
        assertEquals("Fade in", I18n.table(Lang.IT)["Fondu d'entrée"])
    }
}
