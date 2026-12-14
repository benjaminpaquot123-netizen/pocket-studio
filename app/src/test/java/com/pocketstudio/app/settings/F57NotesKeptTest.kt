package com.pocketstudio.app.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * F57, LP-76: « Quand je change de langue puis reviens, mon choix 도레미 est gardé. »
 * A Korean user picks the solfège names (도레미), goes to English and back: the notes they chose stay; a user who never
 * chose still gets each language's own names.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F57NotesKeptTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun back() {
        val app = RuntimeEnvironment.getApplication()
        SettingsStore.update(app) { it.copy(language = Lang.FR, englishNotes = false) }
        app.getSharedPreferences("notation", 0).edit().clear().commit()
        I18n.lang = Lang.FR
    }

    private fun pick(code: String) {
        compose.onNodeWithTag("lang_button").performClick()
        compose.onNodeWithTag("lang_list").performScrollToNode(hasTestTag("lang_$code"))
        compose.onNodeWithTag("lang_$code").performClick()
        compose.waitForIdle()
    }

    private fun roundTrip(english: Boolean, start: Lang = Lang.KO, via: String = "en"): Boolean {
        val app = RuntimeEnvironment.getApplication()
        SettingsStore.load(app)
        SettingsStore.update(app) { it.copy(language = start, englishNotes = english) }
        compose.setContent { PocketStudioTheme { LanguagePicker() } }
        pick(via)
        pick(start.code)
        return SettingsStore.state.value.englishNotes
    }

    @Test
    fun theChosenSolfegeStaysAfterAnotherLanguage() = assertEquals("도레미 chosen in Korean, after English and back", false, roundTrip(english = false))

    @Test
    fun theLanguagesOwnNamesFollowWhenNothingWasChosen() = assertEquals("C D E (Korean's own) after English and back", true, roundTrip(english = true))

    /** Fresh review: a round trip through a language whose own names are the chosen ones must not lose the choice. */
    @Test
    fun theChosenSolfegeStaysAfterASolfegeLanguage() = assertEquals("도레미 chosen in Korean, after French and back", false, roundTrip(english = false, via = "fr"))

    @Test
    fun theChosenLettersStayAfterAnEnglishLanguage() = assertEquals("C D E chosen in French, after English and back", true, roundTrip(english = true, start = Lang.FR, via = "en"))

    @Test
    fun frenchFollowsWhenNothingWasChosen() = assertEquals("Do Ré Mi (French's own) after English and back", false, roundTrip(english = false, start = Lang.FR, via = "en"))
}
