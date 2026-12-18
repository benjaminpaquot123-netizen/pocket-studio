package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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

/**
 * Lot F15, LP-39: « Annuler (défaire) » touched right after a take took it away without a word (a tester lost a whole
 * perf after « Tout couper »). Right after a take, Annuler says what it will erase and asks first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F15TakeUndoConfirmTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))

    private fun ui(
        pads: LivePads = this.pads, takeDone: Boolean = false, played: PlayedTakeUi = PlayedTakeUi.Ready, canUndo: Boolean = true, message: String? = null,
    ) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = canUndo, takeDone = takeDone, perfSeconds = 42, played = played, message = message,
    )

    private fun undoFromMore() {
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
    }

    @Test
    fun afterALiveTakeAnnulerAsksFirst() {
        var shown by mutableStateOf(ui())
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        shown = ui(takeDone = true)
        compose.waitForIdle()
        undoFromMore()
        compose.onNodeWithTag("padlive_undo_confirm").assertIsDisplayed()
        val said = compose.onNodeWithTag("padlive_undo_what", useUnmergedTree = true).fetchSemanticsNode().config
            .first { it.key.name == "Text" }.value.toString()
        assertTrue("says what goes: $said", said.contains("0:42"))
        assertEquals("nothing undone before the answer", 0, undone)
        compose.onNodeWithTag("padlive_undo_keep").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo_confirm").assertDoesNotExist()
        assertEquals("« Garder » keeps the take", 0, undone)
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo_yes").performClick()
        compose.waitForIdle()
        assertEquals("confirmed: one undo", 1, undone)
    }

    @Test
    fun afterATakeOnAPadAnnulerNamesThePad() {
        var shown by mutableStateOf(ui())
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        shown = ui(played = PlayedTakeUi.Done(2))
        compose.waitForIdle()
        shown = ui()
        compose.waitForIdle()
        shown = ui(pads = pads.withAt(1, LiveClip("t.wav", "Ma prise 1", 8)))
        compose.waitForIdle()
        undoFromMore()
        val said = compose.onNodeWithTag("padlive_undo_what", useUnmergedTree = true).fetchSemanticsNode().config
            .first { it.key.name == "Text" }.value.toString()
        assertTrue("names the pad: $said", said.contains("A2"))
        assertEquals(0, undone)
    }

    /** Review: a take put in a brick says Ready and the brick message in the same frame; Annuler still asks. */
    @Test
    fun afterATakeInABrickAnnulerSaysTheBrick() {
        var shown by mutableStateOf(ui())
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        shown = ui(played = PlayedTakeUi.Done(2))
        compose.waitForIdle()
        shown = ui(message = "Ta prise est dans une brique du Live (Plus › Briques).")
        compose.waitForIdle()
        shown = ui()
        compose.waitForIdle()
        undoFromMore()
        val said = compose.onNodeWithTag("padlive_undo_what", useUnmergedTree = true).fetchSemanticsNode().config
            .first { it.key.name == "Text" }.value.toString()
        assertTrue("names the brick: $said", said.contains("brique"))
        assertEquals(0, undone)
    }

    /** Review: a pack picked after a take was dropped changes many pads; that is not « ta prise du pad ». */
    @Test
    fun aPackAfterATakeIsNotTheTake() {
        var shown by mutableStateOf(ui())
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        shown = ui(played = PlayedTakeUi.Done(2))
        compose.waitForIdle()
        shown = ui()
        compose.waitForIdle()
        shown = ui(pads = PadLive.placed(LivePads(), 0, listOf(LiveClip("a.wav", "A", 4), LiveClip("b.wav", "B", 4), LiveClip("c.wav", "C", 4))))
        compose.waitForIdle()
        undoFromMore()
        compose.onNodeWithTag("padlive_undo_confirm").assertDoesNotExist()
        assertEquals(1, undone)
    }

    /** No take just made: Annuler undoes at once, as before. */
    @Test
    fun withoutATakeAnnulerUndoesAtOnce() {
        var undone = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) } }
        undoFromMore()
        compose.onNodeWithTag("padlive_undo_confirm").assertDoesNotExist()
        assertEquals(1, undone)
    }
}
