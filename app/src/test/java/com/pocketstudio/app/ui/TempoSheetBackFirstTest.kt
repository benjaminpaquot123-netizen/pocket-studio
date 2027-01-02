package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * BenStudio Test v18, F131 (red on the phone): the tempo sheet open over the timeline, one Retour closed the timeline
 * (its handler, registered on the studio's window) and left the sheet on screen. Acceptance: « tempo sheet open, one
 * Retour closes the sheet first and nothing else; the second Retour does the usual gesture ». The Retour here is the
 * studio's own (its back dispatcher), as the robot and the system's predictive back send it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class TempoSheetBackFirstTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun backClosesTheTempoSheetBeforeTheTimeline() {
        var timeline by mutableStateOf(true)
        var sheet by mutableStateOf(true)
        var timelineBacks = 0
        compose.setContent {
            PocketStudioTheme {
                // The timeline's Retour, registered before the sheet opens (as AppRoot does).
                androidx.activity.compose.BackHandler(enabled = timeline) { timelineBacks++; timeline = false }
                Box(Modifier.fillMaxSize()) { if (sheet) TempoSheet(124.0, TempoActions(), onClose = { sheet = false }) }
            }
        }
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        assertFalse("one Retour left the tempo sheet on screen", sheet)
        assertEquals("one Retour also closed the timeline under the sheet", 0, timelineBacks)

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals("the second Retour did not do the usual gesture (close the timeline)", 1, timelineBacks)
    }
}
