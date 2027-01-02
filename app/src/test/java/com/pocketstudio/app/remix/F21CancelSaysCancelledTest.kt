package com.pocketstudio.app.remix

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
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
 * Lot F21, DIALOG-53 (tour 5): « Annuler » during the separation left the progress on screen until the model's next
 * checkpoint, then the card went back to its start without a word. Now the touch stops it on screen at once and the
 * card says « annulé », even while the service still winds down (its late progress does not bring the bar back).
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class F21CancelSaysCancelledTest {
    @get:Rule
    val compose = createComposeRule()

    private var cancels = 0

    @After
    fun reset() = SeparationJob.set(SeparationState.Idle)

    private fun show() = compose.setContent {
        PocketStudioTheme {
            val state by SeparationJob.state.collectAsState()
            RemixScreen(RemixUi(true, state, emptyList(), home = true), RemixActions(cancel = { cancels++ }))
        }
    }

    @Test
    fun cancelStopsAtOnceAndSaysCancelled() {
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.4f))
        show()
        compose.onNodeWithTag("remix_cancel").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the service was asked to stop", 1, cancels)
        compose.onNodeWithTag("remix_progress").assertDoesNotExist()
        compose.onNodeWithText("Séparation annulée.").assertExists()
        // The service's last progress before its checkpoint: the bar does not come back.
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.45f))
        compose.waitForIdle()
        compose.onNodeWithTag("remix_progress").assertDoesNotExist()
        // The service's end (cancelled = Idle): the word stays until the next song.
        SeparationJob.set(SeparationState.Idle)
        compose.waitForIdle()
        compose.onNodeWithText("Séparation annulée.").assertExists()
        assertTrue("not busy any more", !SeparationJob.state.value.busy)
        compose.onRoot().captureRoboImage("build/f21/remix_cancelled.png", roborazziOptions = com.github.takahirom.roborazzi.RoborazziOptions(taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record))
    }

    /** Fresh review: after a cancel and its end, the next separation shows its progress again. */
    @Test
    fun theNextSeparationAfterACancelShowsItsProgress() {
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.4f))
        show()
        compose.onNodeWithTag("remix_cancel").performScrollTo().performClick()
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.set(SeparationState.Separating("Autre chanson", 0.1f))
        compose.waitForIdle()
        compose.onNodeWithTag("remix_progress").assertExists()
    }
}
