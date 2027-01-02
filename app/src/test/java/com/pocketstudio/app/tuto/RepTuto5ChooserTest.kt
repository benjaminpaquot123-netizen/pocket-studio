package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-TUTO-5, T17-77: the tutorial's list of styles says it goes on below, and its families bring Trap in one touch. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class RepTuto5ChooserTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR }

    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun show() = compose.setContent {
        PocketStudioTheme { Surface(Modifier.fillMaxSize()) { TutoChooser(start = { _, _ -> }, close = {}) } }
    }

    @Test
    fun theListSaysMoreStylesAreBelow() {
        show()
        compose.waitForIdle()
        assertTrue("no style in sight on arrival", compose.onNodeWithTag("tuto_style_" + StarterWizard.STYLES.first { it.id in TutoCourse.STYLES }.id).fetchSemanticsNode().boundsInWindow.height / 2f >= 48f)
        assertTrue("nothing says the list goes on", there("scroll_hint"))
        // At the end of the list, nothing is left to announce.
        compose.onNodeWithTag("tuto_style_" + StarterWizard.STYLES.last { it.id in TutoCourse.STYLES }.id).performScrollTo()
        if (there("tuto_soon")) compose.onNodeWithTag("tuto_soon").performScrollTo()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertTrue("the end of the list still says there is more", !there("scroll_hint_words"))
    }

    @Test
    fun trapIsOneTouchAway() {
        show()
        // Every style is there on arrival.
        TutoCourse.STYLES.forEach { compose.onNodeWithTag("tuto_style_$it").assertExists() }
        // The list scrolled down first: a family starts at its first style.
        compose.onNodeWithTag("tuto_style_" + StarterWizard.STYLES.last { it.id in TutoCourse.STYLES }.id).performScrollTo()
        compose.onNodeWithTag("tuto_family_Hip-hop").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tuto_style_trap").assertIsDisplayed()
        assertTrue("another family's style is still listed", !there("tuto_style_techno"))
        compose.onNodeWithTag("tuto_family_all").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(TutoCourse.STYLES.toSet(), TutoCourse.STYLES.filter { there("tuto_style_$it") }.toSet())
    }

    /** A small screen, big text, three courses under way: the page keeps its room, and one touch on a family shows a style. */
    @Test
    fun aStyleShowsOnASmallScreen() {
        val under = (1..3).map { TutoResume.UnderWay("p$it", "Morceau $it", TutoProgress(style = "techno")) }
        val font = androidx.compose.runtime.mutableStateOf(1f)
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, font.value)) {
                PocketStudioTheme { Surface(Modifier.fillMaxSize()) { TutoChooser(start = { _, _ -> }, close = {}, fixedLevel = TutoLevel.Facile, others = under) } }
            }
        }
        val got = listOf(1f, 1.3f, 2f).map { f ->
            font.value = f
            compose.waitForIdle()
            compose.onNodeWithTag("tuto_family_Hip-hop").performScrollTo().performClick()
            compose.waitForIdle()
            f to TutoCourse.STYLES.filter { there("tuto_style_$it") }.maxOf { compose.onNodeWithTag("tuto_style_$it").fetchSemanticsNode().boundsInWindow.height / 2f }
        }
        assertTrue("dp of a style in sight: $got", got.all { it.second >= 48f })
    }

    /** Every family offered holds at least one tutorial: no touch leads to an empty list. */
    @Test
    fun noFamilyIsEmpty() {
        show()
        for (f in StarterWizard.FAMILIES.filter { there("tuto_family_$it") }) {
            compose.onNodeWithTag("tuto_family_$f").performScrollTo().performClick()
            compose.waitForIdle()
            assertTrue("$f is empty", TutoCourse.STYLES.any { there("tuto_style_$it") })
        }
        assertTrue(there("tuto_family_Hip-hop"))
    }
}
