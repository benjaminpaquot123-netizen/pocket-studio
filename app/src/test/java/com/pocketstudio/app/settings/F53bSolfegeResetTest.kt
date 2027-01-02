package com.pocketstudio.app.settings

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * F53-B, SOLFEGE: « Quand je remets les réglages à zéro dans une langue qui dit Do Ré Mi (italien, espagnol…),
 * les notes restent en Do Ré Mi ; en anglais ou néerlandais, C D E. »
 * Extends ShellFixesTest#resetKeepsTheLanguagesNoteNames (French and Dutch only) to every language.
 */
@RunWith(RobolectricTestRunner::class)
class F53bSolfegeResetTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun french() {
        SettingsStore.update(app) { it.copy(language = Lang.FR, englishNotes = false) }
    }

    @Test
    fun resetNamesTheNotesTheWayEachLanguageDoes() {
        for (lang in Lang.entries) {
            // Start from the « wrong » naming, so the reset has to pick it.
            SettingsStore.update(app) { it.copy(language = lang, englishNotes = lang.solfege) }
            SettingsStore.reset(app)
            assertEquals("$lang: ${if (lang.solfege) "Do Ré Mi" else "C D E"} after a reset", !lang.solfege, SettingsStore.state.value.englishNotes)
        }
    }
}
