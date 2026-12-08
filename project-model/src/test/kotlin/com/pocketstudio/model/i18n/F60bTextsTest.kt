package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot F60-B: texts read naturally in English, Hindi and Japanese; words that mean two things get a key each. */
class F60bTextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private fun inLang(lang: Lang, fr: String): String {
        I18n.lang = lang
        return tr(fr)
    }

    /** CMA-20: the Remix's line on the pads reads as plain English. */
    @Test
    fun theRemixPadsLineReadsNaturallyInEnglish() {
        assertEquals(
            "The pads just play sounds; the grid squares are what keep the hits.",
            inLang(Lang.EN, "Les pads sonnent, les cases gardent les coups."),
        )
    }
}
