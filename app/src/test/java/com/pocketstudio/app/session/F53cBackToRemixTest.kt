package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F53-C, CMA-09: « depuis Ma chanson, un bouton me ramène au Remix en cours ». A song in the project (its remix row)
 * or a separation running: « Revenir au Remix » is there and opens the Remix page (the same way as the separation's
 * notification). No remix at all: no such button.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F53cBackToRemixTest {
    @get:Rule
    val rule = createComposeRule()

    @Before
    @After
    fun reset() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
    }

    private fun show(rows: List<TimelineRow>) = rule.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { null }, current = 0, pending = null,
                    song = listOf(SongPart(0, 4)), songIndex = -1, playing = false, tempoBpm = 120.0, rows = rows,
                ),
                SessionActions(),
            )
        }
    }

    @Test
    fun aRemixInTheSongBringsItBack() {
        show(listOf(TimelineRow(SongPart.REMIX, "Ma chanson", Color.Magenta)))
        rule.onNodeWithTag("session_back_remix").performScrollTo().assertIsDisplayed().performClick()
        assertTrue("the Remix page is asked", SeparationJob.openRemix.value)
    }

    @Test
    fun aSeparationRunningBringsItBack() {
        SeparationJob.set(SeparationState.Separating("Ma chanson", 0.4f))
        show(emptyList())
        rule.onNodeWithTag("session_back_remix").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun noRemixNoButton() {
        show(emptyList())
        assertEquals(0, rule.onAllNodesWithTag("session_back_remix").fetchSemanticsNodes().size)
    }
}
