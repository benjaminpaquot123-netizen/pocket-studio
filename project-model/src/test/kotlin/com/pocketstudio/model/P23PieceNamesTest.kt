package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** V2-233: the names the app gives to the pieces of a cut song are read in the interface's language, never the user's own. */
class P23PieceNamesTest {
    private val before = I18n.lang

    @After
    fun back() {
        I18n.lang = before
    }

    @Test
    fun theNamesTheAppGaveAreSaidInArabic() {
        I18n.lang = Lang.entries.first { it.rtl }
        assertEquals("الغناء · الجملة 1", DefaultNames.shownPiece("Voix · Phrase 1"))
        assertEquals("الغناء · الضربة 12", DefaultNames.shownPiece("Voix · Coup 12"))
        assertEquals("الغناء · القطعة 3 2", DefaultNames.shownPiece("Voix · Bout 3 2"))
    }

    @Test
    fun theyComeBackToFrenchFromEveryLanguage() {
        Lang.entries.forEach { lang ->
            I18n.lang = lang
            val said = DefaultNames.shownPiece("Voix · Phrase 4")
            I18n.lang = Lang.FR
            assertEquals("from ${lang.name}: « $said »", "Voix · Phrase 4", DefaultNames.shownPiece(said))
        }
    }

    @Test
    fun aNameTheUserGaveIsNeverTranslated() {
        I18n.lang = Lang.entries.first { it.rtl }
        listOf("Voix", "Voix de Léa", "Voix · live", "Léa · Phrase 1", "Voix · Phrase 1 bis", "Phrase 1", "").forEach {
            assertEquals(it, DefaultNames.shownPiece(it))
        }
    }
}
