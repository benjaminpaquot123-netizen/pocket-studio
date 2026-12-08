package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getUnclippedBoundsInRoot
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

/**
 * DIALOG-93 (audit tour 5, seat E/d: « glisse 600 450 600 150 » that started on the « 5 » key of the tempo sheet; the
 * journal's DOIGT line names the key under the finger, the screen's print did not change). Acceptance: « Quand je glisse
 * sur la feuille Tempo, elle défile sans taper de chiffre. » A swipe that starts on a key scrolls the sheet when it is
 * taller than the screen, and never types a figure nor sets a tempo.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TempoSheetSwipeScrollsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var set = 0

    private fun open() {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { TempoSheet(124.0, TempoActions(set = { set++ }), onClose = {}) } }
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun swipeUpFromFive() {
        compose.onNodeWithTag("tempo_key_5").performTouchInput {
            swipe(Offset(centerX, centerY), Offset(centerX, centerY - 300f), durationMillis = 300)
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun shown(): String =
        compose.onNodeWithTag("tempo_display", useUnmergedTree = true).fetchSemanticsNode().config
            .getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString("") { it.text }

    private fun keyTop() = compose.onNodeWithTag("tempo_key_5").getUnclippedBoundsInRoot().top

    @Test
    @Config(qualifiers = "w360dp-h540dp-xxhdpi")
    fun aSwipeStartingOnAKeyScrollsTheSheetAndTypesNothing() {
        open()
        val before = keyTop()
        swipeUpFromFive()
        assertFalse("the swipe typed a figure: « ${shown()} »", shown().startsWith("5"))
        assertEquals("the swipe set a tempo", 0, set)
        assertTrue("the sheet did not scroll (key top $before → ${keyTop()})", keyTop() < before)
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun aSwipeOnASheetThatFitsTypesNothing() {
        open()
        swipeUpFromFive()
        assertEquals("the swipe changed the tempo shown", "124", shown())
        assertEquals("the swipe set a tempo", 0, set)
    }
}
