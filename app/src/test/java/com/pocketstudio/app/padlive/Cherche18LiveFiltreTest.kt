package com.pocketstudio.app.padlive

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: « Filtre » held, « Roulement » touched by another finger meanwhile. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class Cherche18LiveFiltreTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))

    /** The filter held and slid high up its panel, [roll] tapped meanwhile, the filter let go: the resonances told. */
    private fun resonances(roll: Boolean): Pair<List<Float?>, Boolean> {
        val told = ArrayList<Float?>()
        val ui = PadLiveUi(
            pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
            canUndo = true, takeDone = false, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(resonance = { told += it }), clockOf = { -1 }, still = true) } }
        fun centre(tag: String): Offset = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center
        val filter = centre("padlive_fx_filter")
        val rolls = centre("padlive_fx_roll")
        compose.onRoot().performTouchInput { down(0, filter) }
        compose.waitForIdle()
        val area = compose.onNodeWithTag("padlive_held_area", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        compose.onRoot().performTouchInput { moveTo(0, Offset(area.center.x, area.top + 4f)) }
        compose.waitForIdle()
        assertTrue("slid up: $told", (told.last() ?: 0f) > 0.8f)
        if (roll) {
            compose.onRoot().performTouchInput { down(1, rolls) }
            compose.waitForIdle()
            compose.onRoot().performTouchInput { up(1) }
            compose.waitForIdle()
        }
        val panel = compose.onAllNodes(hasTestTag("padlive_held_panel"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        compose.onRoot().performTouchInput { up(0) }
        compose.waitForIdle()
        return told to panel
    }

    /** The reference: the filter alone, let go, its resonance comes back to rest. */
    @Test
    fun theFilterAloneComesBack() = assertEquals(null, resonances(roll = false).first.last())

    @Test
    fun theFilterComesBackAfterARollTappedMeanwhile() = assertEquals("the resonance after letting go", null, resonances(roll = true).first.last())

    @Test
    fun theFiltersPanelStaysWhileItIsHeld() = assertTrue("« Filtre » still held, its panel is gone", resonances(roll = true).second)
}
