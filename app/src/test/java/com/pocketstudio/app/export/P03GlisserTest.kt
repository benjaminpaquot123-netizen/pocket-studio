package com.pocketstudio.app.export

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-03, V1-170: « Dans la feuille de partage, je glisse pour remonter la liste : la feuille reste ouverte. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h560dp-xxhdpi")
class P03GlisserTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var open by mutableStateOf(true)

    private fun sheet() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    if (open) ShareSheet(
                        ShareSheetUi("Mon tube", seconds = 180, parts = 6, checks = listOf(ShareCheck.Muted(listOf("Kick"), listOf(0)))),
                        ShareSheetActions(close = { open = false }, sendProject = {}),
                    )
                }
            }
        }
        settle()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
    }

    /** How far the sheet's list is scrolled. */
    private fun scrolled(): Float = compose.onAllNodes(
        androidx.compose.ui.test.SemanticsMatcher("scrolls") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsActions.ScrollBy) != null },
        useUnmergedTree = true,
    ).fetchSemanticsNodes().maxOf { it.config[SemanticsProperties.VerticalScrollAxisRange].value() }

    private fun slide(from: Float, to: Float, millis: Long) {
        compose.onNodeWithTag("share_sheet").performTouchInput { swipe(Offset(centerX, height * from), Offset(centerX, height * from + height * (to - from)), millis) }
        settle()
    }

    private fun backUp(millis: Long) {
        sheet()
        slide(0.6f, 0.1f, 400)
        assertTrue("the list does not scroll here: the test proves nothing", scrolled() > 0f)
        slide(0.2f, 1.4f, millis)
        assertTrue("the slide back up the list closed the sheet ($millis ms)", open)
        assertEquals("the list is not back at its top", 0f, scrolled(), 0.5f)
        compose.onNodeWithTag("share_go").assertIsDisplayed()
    }

    @Test
    fun aSlideBackUpTheListKeepsTheSheet() = backUp(500)

    @Test
    fun aQuickSlideBackUpTheListKeepsTheSheet() = backUp(120)

    /** Not lost: from the top of the list, a slide down still closes the sheet. */
    @Test
    fun fromTheTopASlideDownStillCloses() {
        sheet()
        assertEquals(0f, scrolled(), 0.5f)
        slide(0.2f, 1.4f, 200)
        assertFalse("a slide down from the top no longer closes the sheet", open)
    }
}
