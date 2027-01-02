package com.pocketstudio.model.i18n

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * DIALOG-113 (lot RESTES-4): the assistant's « Aperçu : … » under its little grids is written in every language, as a
 * preview (its first word), in the file of the lot (i18n/<lang>/restes4.json).
 */
class Restes4PreviewTextTest {
    private val key = "Aperçu : tu pourras changer ces cases plus tard dans la grille."

    @Test
    fun thePreviewNoteIsTranslatedEverywhere() {
        val missing = Lang.entries.filter { it != Lang.FR }.filter { lang ->
            val text = I18n.area(lang, "restes4")[key]
            text == null || text == key || text.length < 10
        }
        assertTrue("no « Aperçu » note in ${missing.map { it.code }}", missing.isEmpty())
    }
}
