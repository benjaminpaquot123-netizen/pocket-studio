package com.pocketstudio.app.padlive

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performClick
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

/** Lot C18T-31: two fingers rolling on one pad, the held effects with TalkBack. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t31LiveDeuxDoigtsTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 1, oneShot = true)))
    private val ui = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = true, takeDone = false, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
    )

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

    /** TalkBack's second double tap turns the effect off; and so does its button going away. */
    @Test
    fun theSecondDoubleTapAndTheBigPadsTurnTheEchoOff() {
        val told = ArrayList<Boolean>()
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(echo = { told += it }), clockOf = { -1 }, still = true) } }
        fun tap() {
            compose.onNodeWithTag("padlive_fx_echo").performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
        }
        tap()
        tap()
        assertEquals(listOf(true, false), told)
        tap()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_open").performClick()
        compose.waitForIdle()
        assertEquals("left on, then its button gone", listOf(true, false, true, false), told)
    }
}
