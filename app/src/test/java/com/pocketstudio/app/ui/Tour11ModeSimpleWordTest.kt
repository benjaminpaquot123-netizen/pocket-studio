package com.pocketstudio.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tour 11, MISC-17-mode: « Je ne lis pas "tuto Facile" : le mode s'appelle Simple partout. » The card of the simple mode
 * under « J'apprends » promised a « tuto Facile », a name the app does not show anywhere else.
 */
@RunWith(RobolectricTestRunner::class)
class Tour11ModeSimpleWordTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theSimpleCardNamesTheSimpleTutorial() {
        compose.setContent { PocketStudioTheme { ModeCards(mark = null, tuto = true, choose = {}) } }
        compose.onNodeWithText("Avec le tuto Simple").assertExists()
        assertEquals(0, compose.onAllNodesWithText("tuto Facile", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun everyLanguageSaysIt() {
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            val t = I18n.area(lang, "mode")
            assertTrue("$lang", t["Avec le tuto Simple"]?.isNotBlank() == true)
            assertTrue("$lang still has the old line", "Avec le tuto Facile" !in t)
        }
    }
}
