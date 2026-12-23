package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-RESTES-B, T17-29: an empty pad touched during « Préparation… » opens the sounds once the preparation is over,
 * if it is still empty (it opened at once, over a pad about to be filled).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xxhdpi")
class RepRestesBEmptyPadTest {
    @get:Rule
    val compose = createComposeRule()

    private fun ui(pads: LivePads, busy: String?, page: Int = 0) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = page, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4, busy = busy, canUndo = false,
    )

    private fun sounds(n: Int) = PadLive.placed(LivePads(), 0, List(n) { LiveClip("t$it.wav", "Techno $it", 4) })

    private val busy = "Préparation des pads prêts à jouer…"
    private var shown by mutableStateOf(ui(LivePads(), busy))
    private val opened = ArrayList<Int>()

    private fun show() = compose.setContent {
        PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(browse = { opened += it }), clockOf = { -1 }, still = true) }
    }

    private fun touch(pad: Int) {
        compose.onNodeWithTag("padlive_pad_$pad").performClick()
        compose.waitForIdle()
    }

    private fun later(ms: Long) {
        // The screen sees what changed before the time passes.
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    @Test
    fun theSoundsOpenOnceThePreparationIsOver() {
        show()
        touch(5)
        later(1_000)
        assertEquals("nothing opens during the preparation", emptyList<Int>(), opened)
        shown = ui(LivePads(), null)
        later(1_000)
        assertEquals("the sounds open for the pad touched", listOf(5), opened)
        later(2_000)
        assertEquals("once", listOf(5), opened)
    }

    @Test
    fun aPadFilledMeanwhileOpensNothing() {
        show()
        touch(5)
        shown = ui(LivePads(), null)
        // The sounds may land a moment after the word goes.
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(100)
        shown = ui(sounds(16), null)
        later(2_000)
        assertEquals(emptyList<Int>(), opened)
    }

    /** Only the last pad touched, and only on the page still shown. */
    @Test
    fun theLastPadTouchedWinsAndAnotherPageForgetsIt() {
        show()
        touch(3)
        touch(6)
        shown = ui(LivePads(), null)
        later(1_000)
        assertEquals(listOf(6), opened)
        opened.clear()
        shown = ui(LivePads(), busy)
        compose.waitForIdle()
        touch(2)
        shown = ui(LivePads(), busy, page = 1)
        compose.waitForIdle()
        shown = ui(LivePads(), null, page = 1)
        later(1_000)
        assertEquals(emptyList<Int>(), opened)
    }

    /** Ready, or on a page that already plays: the sounds open at once, as before. */
    @Test
    fun elsewhereTheSoundsOpenAtOnce() {
        shown = ui(LivePads(), null)
        show()
        touch(4)
        assertEquals(listOf(4), opened)
        shown = ui(sounds(8), busy)
        compose.waitForIdle()
        touch(12)
        assertEquals(listOf(4, 12), opened)
    }
}
