package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** DIALOG-97: renaming a project on a 360 dp phone, « effacer le nom » and « annuler » are told apart (no two ✕ side by side). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepMotsRenameTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private var lang by mutableStateOf(Lang.FR)
    private var dismissed = 0

    private fun show(fontScale: Float = 1f) {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    PocketStudioTheme { RenameProjectBar("Mon morceau", onDone = {}, onDismiss = { dismissed++ }) }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun cancelIsAWordNotASecondCross() {
        show()
        val words = compose.onAllNodes(hasText(tr("Annuler")) and hasAnyAncestor(hasTestTag("rename_project_cancel")), useUnmergedTree = true)
        assertEquals("the button beside the field's ✕ is written « Annuler »", 1, words.fetchSemanticsNodes().size)
        compose.onNodeWithTag("rename_project_cancel").performClick()
        assertEquals(1, dismissed)
    }

    private fun wholeInEveryLanguage(fontScale: Float) {
        show(fontScale)
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            CutWords.under(compose, "rename_project_bar").mapTo(problems) { "${l.code}: $it" }
            val field = compose.onNodeWithTag("rename_project_field").getBoundsInRoot()
            if (field.right - field.left < 110.dp) problems += "${l.code}: the name's field is only ${field.right - field.left} wide"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun theBarsWordsAreWhole() = wholeInEveryLanguage(1f)

    @Test fun theBarsWordsAreWholeAt130() = wholeInEveryLanguage(1.3f)
}
