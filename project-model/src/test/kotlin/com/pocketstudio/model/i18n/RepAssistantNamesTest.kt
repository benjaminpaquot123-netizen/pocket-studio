package com.pocketstudio.model.i18n

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-ASSISTANT, T12-25 and T17-108: the tracks the assistant makes (« Doublure », « Texture », « Boucle ») are
 * shown in the user's language, whatever the song was made in; the file keeps the French name.
 */
class RepAssistantNamesTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private fun shownInEveryLanguage(vararg names: String) {
        val bad = ArrayList<String>()
        for (lang in Lang.entries - Lang.FR) {
            I18n.lang = lang
            for (fr in names) {
                val word = I18n.table(lang)[fr]
                if (word.isNullOrBlank()) bad += "$lang « $fr »: no translation"
                else if (DefaultNames.shown(fr) != word) bad += "$lang « $fr »: shown « ${DefaultNames.shown(fr)} », expected « $word »"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        I18n.lang = Lang.FR
        names.forEach { assertEquals(it, DefaultNames.shown(it)) }
    }

    /** T12-25. */
    @Test
    fun theLayerTracksAreInTheUsersLanguage() = shownInEveryLanguage(StarterWizard.DOUBLE_TRACK, StarterWizard.TEXTURE_TRACK)

    /** T17-108. */
    @Test
    fun theLoopTrackIsInTheUsersLanguage() = shownInEveryLanguage(StarterWizard.LOOP_TRACK)
}
