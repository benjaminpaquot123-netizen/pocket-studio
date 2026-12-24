package com.pocketstudio.app.synth

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-04, V1-171: « Je touche la flèche au bout des onglets de pistes : la rangée avance et montre les pistes suivantes. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t04TrackArrowTest {
    @get:Rule
    val compose = createComposeRule()

    private fun at() = compose.onNodeWithTag("track_bar", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange].value()
    private fun inSight() = (0 until 8).filter { i ->
        val row = compose.onNodeWithTag("track_bar", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val chip = compose.onAllNodesWithTag("track_$i", useUnmergedTree = true).fetchSemanticsNodes().single()
        chip.boundsInRoot.width > 0f && chip.positionInRoot.x < row.right && chip.positionInRoot.x + chip.size.width > row.left
    }

    @Test
    fun theArrowShowsTheNextTracks() {
        var picked = -1
        compose.setContent { PocketStudioTheme { TrackBar(TracksUi(List(8) { InstrumentTrack(it, "Nappe claire $it") }, 0, select = { picked = it })) } }
        compose.waitForIdle()
        val first = inSight()
        compose.onNodeWithTag("track_bar_more", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        val next = inSight()
        assertTrue("the row moved: ${at()}", at() > 0f)
        assertTrue("$first then $next", next.last() > first.last())
        assertTrue("no track skipped: $first then $next", next.first() <= first.last() + 1)
        // On to the end, then back to the start.
        var guard = 0
        while (compose.onAllNodesWithTag("track_bar_more", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() && guard++ < 12) {
            compose.onNodeWithTag("track_bar_more", useUnmergedTree = true).performClick()
            compose.waitForIdle()
        }
        assertEquals("the last track", 7, inSight().last())
        guard = 0
        while (compose.onAllNodesWithTag("track_bar_less", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() && guard++ < 12) {
            compose.onNodeWithTag("track_bar_less", useUnmergedTree = true).performClick()
            compose.waitForIdle()
        }
        assertEquals("back to the first", first, inSight())
        assertEquals("no track chosen on the way", -1, picked)
    }
}
