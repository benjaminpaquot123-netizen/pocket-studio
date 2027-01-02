package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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

/** Lot C18T-31: red proofs on the Pad Live screen itself. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t31LivePadsEcranTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))

    private fun ui(pads: LivePads = this.pads, takeDone: Boolean = false) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = true, takeDone = takeDone, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
    )

    /** What « Annuler » does and asks after a take, a pad changed since, and [detour]. */
    private fun undoneAfter(detour: Boolean): Pair<Int, Int> {
        var shown by mutableStateOf(ui())
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        shown = ui(takeDone = true)
        compose.waitForIdle()
        shown = ui(pads = PadLive.placed(pads, 0, listOf(LiveClip("c.wav", "Clap", 4))), takeDone = true)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        if (detour) {
            compose.onNodeWithTag("padlive_party_open").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("padlive_party_leave").performClick()
            compose.waitForIdle()
            if (compose.onAllNodes(androidx.compose.ui.test.hasTestTag("padlive_undo")).fetchSemanticsNodes().isEmpty()) compose.onNodeWithTag("padlive_more").performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
        return undone to compose.onAllNodes(androidx.compose.ui.test.hasTestTag("padlive_undo_confirm")).fetchSemanticsNodes().size
    }

    /** The reference: a pad changed after the take, « Annuler » undoes it at once. */
    @Test
    fun undoAfterAPadChangeUndoesAtOnce() = assertEquals("undone, asked", 1 to 0, undoneAfter(detour = false))

    /** The same after a look at « Gros pads »: it does not say that the take goes. */
    @Test
    fun undoAfterBigPadsNamesTheRightThing() = assertEquals("undone, asked", 1 to 0, undoneAfter(detour = true))

    /** TalkBack's double tap on « Filtre » and « Roulement » does something. */
    @Test
    fun theFilterAndTheRollAnswerTalkBack() {
        val filter = ArrayList<Float?>()
        val roll = ArrayList<Any?>()
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(filter = { filter += it }, roll = { roll += it }), clockOf = { -1 }, still = true) } }
        compose.onNodeWithTag("padlive_fx_filter").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithTag("padlive_fx_roll").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue("filter $filter, roll $roll", filter.any { it != null } && roll.any { it != null })
        compose.onNodeWithTag("padlive_fx_filter").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithTag("padlive_fx_roll").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue("off again: filter $filter, roll $roll", filter.last() == null && roll.last() == null)
    }
}
