package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-5 (restes F27), on the real tempo sheet (not the bare keypad):
 * - DIALOG-92: « Quand je tape 112 sur le pavé du tempo, la feuille ne bouge pas entre deux chiffres. »
 * - DIALOG-93: « Quand je glisse sur la feuille Tempo, elle défile sans taper de chiffre. »
 * - DIALOG-94: « Quand le tuto est ouvert, je peux lire les textes de la feuille Tempo. »
 */
@RunWith(RobolectricTestRunner::class)
class Barre5TempoSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() {
        TutoHints.active = false
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    private fun top(tag: String) = node(tag).boundsInWindow.top

    private fun shown(tag: String) = node(tag).config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }

    /** [panel] stands in for the tuto's panel: drawn in the studio's window, under the sheet's bottom half. */
    private fun open(set: (Double) -> Unit = {}, panel: (() -> Unit)? = null) {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    if (panel != null) {
                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.5f).testTag("f27_panel").clickable { panel() })
                    }
                    TempoSheet(120.0, TempoActions(set = set), onClose = {})
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun typing112KeepsTheSheetStill() {
        var chosen: Double? = null
        open(set = { chosen = it })
        // Keys never pressed here: a pressed key shrinks for a moment (pressScale), which is its own feedback, not the sheet moving.
        val tags = listOf("tempo_close", "tempo_display", "tempo_range", "tempo_key_3", "tempo_key_0", "tempo_key_ok", "tempo_tap")
        val before = tags.map(::top)
        // Frame by frame: a jump that an animation undoes within half a second is caught too.
        compose.mainClock.autoAdvance = false
        listOf("1", "1", "2").forEachIndexed { i, d ->
            compose.onNodeWithTag("tempo_key_$d").performClick()
            repeat(30) { f ->
                compose.mainClock.advanceTimeByFrame()
                assertEquals("the sheet moved after ${i + 1} figure(s), frame $f", before, tags.map(::top))
            }
        }
        assertEquals("112", shown("tempo_display"))
        compose.mainClock.autoAdvance = true
        compose.onNodeWithTag("tempo_key_ok").performClick()
        compose.waitForIdle()
        assertEquals(112.0, chosen)
    }

    @Test
    @Config(qualifiers = "w360dp-h480dp-xxhdpi")
    fun aSwipeOnTheKeypadScrollsAndTypesNothing() {
        open()
        val display = shown("tempo_display")
        val keyTop = top("tempo_key_5")
        compose.onNodeWithTag("tempo_key_5").performTouchInput { swipeUp(startY = centerY, endY = centerY - 400f) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertEquals("a swipe typed a figure", display, shown("tempo_display"))
        val scrolled = keyTop - top("tempo_key_5")
        assertTrue("the swipe did not scroll the sheet", scrolled > 0f)
        // Back down by exactly the scrolled distance: the sheet scrolls back, it is not dragged shut.
        compose.onNodeWithTag("tempo_key_5").performTouchInput { swipeDown(startY = centerY, endY = centerY + scrolled) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertEquals("a swipe down typed a figure", display, shown("tempo_display"))
        // The sheet is still open and the check reads the display: a real touch on « 5 » shows 5.
        compose.onNodeWithTag("tempo_key_5").performClick()
        compose.waitForIdle()
        assertEquals("5", shown("tempo_display"))
    }

    /** A short slide that stays on the key (past the touch slop), on a sheet with nothing to scroll: still no figure. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun aShortSlideOnAKeyTypesNothing() {
        open()
        val display = shown("tempo_display")
        for (dy in listOf(-60f, 60f)) {
            compose.onNodeWithTag("tempo_key_5").performTouchInput {
                down(center)
                moveBy(androidx.compose.ui.geometry.Offset(0f, dy / 2))
                moveBy(androidx.compose.ui.geometry.Offset(0f, dy / 2))
                up()
            }
            compose.waitForIdle()
            assertEquals("a slide of ${dy.toInt()} px typed a figure", display, shown("tempo_display"))
        }
        // The check reads the display: a real touch on « 5 » does show 5.
        compose.onNodeWithTag("tempo_key_5").performClick()
        compose.waitForIdle()
        assertEquals("5", shown("tempo_display"))
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun withTheTutoOpenTheSheetTextsAreReadable() {
        TutoHints.active = true
        var panelTouches = 0
        open(panel = { panelTouches++ })
        // The sheet is a window of its own, above the tuto's panel (drawn in the studio's window): each text is on screen.
        val window = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().maxOf { it.boundsInWindow.bottom }
        for (tag in listOf("tempo_close", "tempo_display", "tempo_range", "tempo_preset_120", "tempo_key_5", "tempo_tap")) {
            compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
            val b = node(tag).boundsInWindow
            assertTrue("$tag off screen ($b, window bottom $window)", b.top >= 0f && b.bottom <= window + 1f && b.height > 0f)
        }
        // A touch on the sheet's keypad (over the panel) lands on the sheet, not on the panel under it.
        compose.onNodeWithTag("tempo_key_5").performClick()
        compose.waitForIdle()
        assertEquals("5", shown("tempo_display"))
        assertEquals("the panel under the sheet took the touch", 0, panelTouches)
    }
}
