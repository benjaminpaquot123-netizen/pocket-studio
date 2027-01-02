package com.pocketstudio.app.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F57, LP-75: « Quand je remets les réglages à zéro, l'appli demande confirmation puis dit ce qui a été remis. »
 * The reset button asks first (cancel: nothing changes), and once confirmed it says what went back and what stayed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F57SettingsResetTest {
    @get:Rule
    val compose = createComposeRule()

    private var resets = 0

    private fun show() = compose.setContent {
        PocketStudioTheme { SettingsScreen(AppSettings(), "1", SettingsActions(reset = { resets++ })) }
    }

    @Test
    fun resetAsksFirstAndCancelChangesNothing() {
        show()
        compose.onNodeWithTag("settings_reset").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("no reset before the confirmation", 0, resets)
        compose.onNodeWithTag("settings_reset_cancel").performClick()
        compose.waitForIdle()
        assertEquals("cancelled: nothing reset", 0, resets)
        assertTrue("no « done » after a cancel", compose.onAllNodesWithTag("settings_reset_done").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun confirmedResetSaysWhatWentBack() {
        show()
        compose.onNodeWithTag("settings_reset").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("settings_reset_confirm").performClick()
        compose.waitForIdle()
        assertEquals("reset once, after the confirmation", 1, resets)
        compose.onNodeWithTag("settings_reset_done").performScrollTo().assertIsDisplayed()
    }
}
