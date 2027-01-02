package com.pocketstudio.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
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
 * Tour 10, lot T10-AIDE, MISC-13: on a phone held sideways the Plus list (two panes) ended on a card cut by the screen's
 * bottom edge, with nothing saying more stood below. Acceptance: « En paysage, la carte coupée de Plus montre qu'il y a
 * une suite. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w780dp-h360dp")
class Tour10AidePlusLandscapeTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private fun entries(simple: Boolean) = plusEntries(
        home = {}, projects = {}, glossary = {}, missions = {}, simple = simple, setSimple = {}, bugReport = {},
        simpleWays = SimplePlusWays({}, {}, {}, {}, {}),
    )

    private fun saysMore(simple: Boolean, lang: Lang) {
        I18n.lang = lang
        val all = entries(simple)
        compose.setContent {
            PocketStudioTheme {
                PlusSpace(all, page = null, open = {}, back = {}, widePage = ToolPage.Aide, leave = if (simple) ({}) else null) { }
            }
        }
        compose.waitForIdle()
        val hints = compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("$lang: the Plus list is cut by the bottom edge and says nothing", hints.isNotEmpty())
        // Scrolled to its end, the list stops saying more.
        val last = all.last()
        compose.onNodeWithTag(if (last.page != null) "tool_${last.page.name}" else "plus_${last.key}").performScrollTo()
        compose.waitForIdle()
        assertTrue("$lang: at the end the hint still shows",
            compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    @Test fun fullFrench() = saysMore(simple = false, lang = Lang.FR)

    @Test fun simpleFrench() = saysMore(simple = true, lang = Lang.FR)

    @Test fun fullDutch() = saysMore(simple = false, lang = Lang.NL)
}
