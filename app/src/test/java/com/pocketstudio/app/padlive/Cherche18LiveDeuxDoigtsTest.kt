package com.pocketstudio.app.padlive

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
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

/** CHERCHE-18, zone live: two fingers rolling on one pad, the held effects with TalkBack. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class Cherche18LiveDeuxDoigtsTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 1, oneShot = true)))
    private val ui = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = true, takeDone = false, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
    )

    /** How many hits are heard from three touches of one pad: one finger, or two that overlap a little as a drummer's do. */
    private fun hits(overlap: Boolean): Int {
        var n = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(touch = { _, down -> if (down) n++ }), clockOf = { -1 }, still = true) } }
        val box = compose.onNodeWithTag("padlive_pad_0", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val a = box.center + Offset(-12f, 12f)
        val b = box.center + Offset(12f, 12f)
        compose.onRoot().performTouchInput {
            down(0, a)
            if (!overlap) up(0)
            advanceEventTime(40)
            down(1, b)
            if (overlap) up(0)
            advanceEventTime(40)
            if (!overlap) up(1)
            down(0, a)
            if (overlap) up(1)
            advanceEventTime(40)
            up(0)
        }
        compose.waitForIdle()
        return n
    }

    /** Witness: three separate touches, three hits. */
    @Test
    fun threeSeparateTouchesAreThreeHits() = assertEquals(3, hits(overlap = false))

    @Test
    fun twoFingersRollingLoseNoHit() = assertEquals("hits heard from three touches", 3, hits(overlap = true))

    /** TalkBack's double tap on a held effect: on for longer than nothing. */
    private fun answers(tag: String, actions: (tell: (Boolean) -> Unit) -> PadLiveActions) {
        val told = ArrayList<Pair<Boolean, Long>>()
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, actions { told += it to compose.mainClock.currentTime }, clockOf = { -1 }, still = true) } }
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        val on = told.firstOrNull { it.first }?.second
        val off = told.lastOrNull { !it.first }?.second
        assertTrue("$tag told $told", on != null && (off == null || off - on >= 100))
    }

    @Test
    fun theEchoAnswersTalkBack() = answers("padlive_fx_echo") { tell -> PadLiveActions(echo = tell) }


}
