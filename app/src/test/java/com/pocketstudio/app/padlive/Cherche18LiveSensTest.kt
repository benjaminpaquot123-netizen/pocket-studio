package com.pocketstudio.app.padlive

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LivePanelTab
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveDivision
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: the rolls in Arabic (right to left), and a Hindi sound's file name. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveSensTest {
    @get:Rule
    val compose = createComposeRule()

    /** Live › Effets › Répéter: the roll told for a finger put on each pad. */
    private fun liveRolls(dir: LayoutDirection): List<LiveDivision?> {
        val told = ArrayList<LiveDivision?>()
        val actions = LiveActions(roll = { if (it != null) told += it })
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                PocketStudioTheme { LiveScreen(LiveScreenUi(Project(), LiveState.on(0), clock = 5, playing = true), actions, initialTab = LivePanelTab.Effets) }
            }
        }
        compose.onNodeWithTag("live_page_ROLLS").performClick()
        compose.waitForIdle()
        LiveDivision.ROLLS.take(3).forEach { d ->
            val at = compose.onNodeWithTag("live_roll_${d.name}", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center
            compose.onRoot().performTouchInput { down(at); up() }
            compose.waitForIdle()
        }
        return told
    }

    /** The reference: left to right, the pad touched is the one that rolls. */
    @Test
    fun leftToRightTheRollTouchedPlays() = assertEquals(LiveDivision.ROLLS.take(3), liveRolls(LayoutDirection.Ltr))

    @Test
    fun rightToLeftTheRollTouchedPlays() = assertEquals(LiveDivision.ROLLS.take(3), liveRolls(LayoutDirection.Rtl))

    /** Pad Live: « Roulement » held, the finger slid onto 1/32: the roll told last. */
    private fun heldRoll(dir: LayoutDirection): LiveDivision? {
        val told = ArrayList<LiveDivision?>()
        val pads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))
        val ui = PadLiveUi(
            pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
            canUndo = true, takeDone = false, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
        )
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(roll = { told += it }), clockOf = { -1 }, still = true) }
            }
        }
        fun centre(tag: String): Offset = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center
        val button = centre("padlive_fx_roll")
        compose.onRoot().performTouchInput { down(0, button) }
        compose.waitForIdle()
        val to = centre("padlive_roll_thirty_second")
        compose.onRoot().performTouchInput { moveTo(0, to) }
        compose.waitForIdle()
        val last = told.lastOrNull()
        compose.onRoot().performTouchInput { up(0) }
        compose.waitForIdle()
        return last
    }

    @Test
    fun leftToRightTheHeldRollIsTheOneUnderTheFinger() = assertEquals(LiveDivision.THIRTY_SECOND, heldRoll(LayoutDirection.Ltr))

    @Test
    fun rightToLeftTheHeldRollIsTheOneUnderTheFinger() = assertEquals(LiveDivision.THIRTY_SECOND, heldRoll(LayoutDirection.Rtl))

    /** « Pistes séparées »: a pad named in Hindi keeps its vowel signs in the file's name. */
    @Test
    fun aHindiNameStaysWholeInTheFileName() {
        val label = PerfExport.label(0, LiveClip("k.wav", "मेरी ताली", 4))
        assertTrue(label, label.endsWith("मेरी-ताली"))
    }
}
