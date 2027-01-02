package com.pocketstudio.app.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, lot RESTES2, MISC-17 (mode): « Je ne lis nulle part "tuto Facile" : le mode s'appelle Simple partout. »
 * The Simple card of « J'apprends » said « Avec le tuto Facile ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class Tour11R2ModeWordsTest {
    @get:Rule val compose = createComposeRule()

    private fun allTexts(): List<String> = compose.onAllNodes(SemanticsMatcher("any text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }

    @Test
    fun theSimpleCardSaysSimpleNotFacile() {
        compose.setContent { PocketStudioTheme { ModeCards(mark = null, tuto = true) {} } }
        compose.waitForIdle()
        val texts = allTexts()
        assertTrue("no « Facile » on the mode cards: $texts", texts.none { it.contains("Facile") })
        assertTrue("the Simple card names its tutorial « Simple »: $texts", texts.any { it == "Avec le tuto Simple" })
    }

    @Test
    fun everyLanguageCarriesTheNewWords() {
        val missing = Lang.PICKER.filter { it != Lang.FR }.filter { lang -> I18n.table(lang)["Avec le tuto Simple"] == null }
        assertTrue("« Avec le tuto Simple » translated in every language: missing $missing", missing.isEmpty())
    }
}
