package com.pocketstudio.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * Tour 10, lot T10-AIDE, mo16 and MISC-05: with big text the « Mode de ce projet » dialog cut the Pro card's badge
 * (« En ce mom… », a lone blue dot when narrower), cut the Pro card and pushed « Fermer » out of sight.
 * Acceptance: « En grande police, le badge du mode Pro se lit en entier » and « En grande police, la carte Pro se lit
 * en entier et je peux fermer le choix du mode. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour10AideModeChoiceTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private fun readsWholeAndCloses(simple: Boolean, lang: Lang) {
        I18n.lang = lang
        compose.setContent { PocketStudioTheme { ModeSwitchDialog(simple = simple, choose = {}, close = {}) } }
        compose.waitForIdle()
        val cut = CutWords.under(compose, "mode_switch") + CutWords.under(compose, "mode_switch_close")
        assertTrue("$lang: cut words $cut", cut.isEmpty())
        compose.onNodeWithTag("mode_mark", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mode_switch_close").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun proBadgeAndCloseAt200() = readsWholeAndCloses(simple = false, lang = Lang.FR)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun simpleBadgeAndCloseAt200() = readsWholeAndCloses(simple = true, lang = Lang.FR)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun proBadgeAndCloseAt200InDutch() = readsWholeAndCloses(simple = false, lang = Lang.NL)

    @Test @Config(qualifiers = "w320dp-h640dp", fontScale = 1.3f)
    fun proBadgeAndCloseSmallPhone() = readsWholeAndCloses(simple = false, lang = Lang.FR)
}
