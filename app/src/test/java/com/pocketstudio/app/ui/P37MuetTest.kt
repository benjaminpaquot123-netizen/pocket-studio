package com.pocketstudio.app.ui

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-37, S-mix-4: « Mode Simple, une piste est coupée : le bouton qui la rend dit « Remettre », pas « Activer ». » */
@RunWith(RobolectricTestRunner::class)
class P37MuetTest {
    @After
    fun tearDown() { I18n.lang = Lang.FR }

    @Test
    fun theButtonThatGivesATrackBackSaysRemettre() {
        assertEquals("Remettre", MuteSolo.muteCaption(true))
        assertEquals("Couper", MuteSolo.muteCaption(false))
    }

    /** « Remettre » of the settings is « Reset » elsewhere: never the word under a track's sound. */
    @Test
    fun itIsNeverTheWordThatResetsSettings() {
        for (l in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = l
            assertNotEquals("${l.code}: not translated", "Remettre", MuteSolo.muteCaption(true))
            assertNotEquals(l.code, tr("Remettre"), MuteSolo.muteCaption(true))
            assertNotEquals(l.code, MuteSolo.muteCaption(false), MuteSolo.muteCaption(true))
        }
    }
}
