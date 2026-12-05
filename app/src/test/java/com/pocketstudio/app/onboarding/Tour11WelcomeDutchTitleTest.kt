package com.pocketstudio.app.onboarding

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, A4-L9 (screens review, tour 10): in Dutch at 130 %, the welcome's opening words ran on three lines and more.
 * In Dutch, the title of « Bienvenue » holds on two lines at most.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Tour11WelcomeDutchTitleTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun theDutchTitleHoldsOnTwoLines() {
        I18n.lang = Lang.NL
        compose.setContent { PocketStudioTheme { WelcomeScreen(WelcomeActions()) } }
        compose.waitForIdle()
        val node = compose.onNodeWithText(WELCOME_TITLE_FOR_TEST(), substring = true, useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val l = layouts.first()
        assertTrue("« ${l.layoutInput.text.text} » on ${l.lineCount} lines", l.lineCount <= 2 && !l.hasVisualOverflow)
    }

    /** At 200 %, never cut on « … » either. */
    @Test
    @Config(fontScale = 2f)
    fun theDutchTitleIsNeverCutAtBigText() {
        I18n.lang = Lang.NL
        compose.setContent { PocketStudioTheme { WelcomeScreen(WelcomeActions()) } }
        compose.waitForIdle()
        val node = compose.onNodeWithText(WELCOME_TITLE_FOR_TEST(), substring = true, useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val l = layouts.first()
        assertTrue("« ${l.layoutInput.text.text} » cut", (0 until l.lineCount).none { l.isLineEllipsized(it) } && !l.hasVisualOverflow)
    }

    private fun WELCOME_TITLE_FOR_TEST() = tr("Bienvenue ! Fais ta musique sur ton appareil. Par quoi on commence ?").substringBefore("!")
}
