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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F15, LP-46: « Pack : Techno » put new pads on the page and the old ones were gone, the way back hidden under « Plus ».
 * Once a pack has brought its pads, a visible « Annuler » under them gives the pads of before back.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F15PackUndoTest {
    @get:Rule
    val compose = createComposeRule()

    private val before: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 4)))
    private val after: LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("t.wav", "Techno", 4)))

    private fun ui(pads: LivePads, busy: String? = null, canUndo: Boolean = false) =
        PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4, busy = busy, canUndo = canUndo)

    @Test
    fun aPackJustLoadedOffersAVisibleUndo() {
        var shown by mutableStateOf(ui(before))
        var undone = 0
        val actions = PadLiveActions(
            choosePack = { shown = ui(before, busy = "Préparation du pack Techno…") },
            undo = { undone++; shown = ui(before, canUndo = false) },
        )
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, actions, clockOf = { -1 }, still = true) } }
        compose.onNodeWithTag("padlive_pack_undo").assertDoesNotExist()
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(after, canUndo = true)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_undo").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals("one undo: the pads of before", 1, undone)
        compose.onNodeWithTag("padlive_pack_undo").assertDoesNotExist()
    }

    /** A pack that failed (busy, then the same pads) offers nothing; an edit after the pack takes the offer away. */
    @Test
    fun noOfferWhenNothingChangedOrSomethingElseChanged() {
        var shown by mutableStateOf(ui(before))
        val actions = PadLiveActions(choosePack = { shown = ui(before, busy = "Préparation du pack Techno…") })
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, actions, clockOf = { -1 }, still = true) } }
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(before)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_undo").assertDoesNotExist()
        // Again, and this time the pads came; then the player edits a pad: « Annuler » would undo that edit, not the pack.
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(after, canUndo = true)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_undo").assertIsDisplayed()
        shown = ui(PadLive.placed(after, 1, listOf(LiveClip("x.wav", "Autre", 4))), canUndo = true)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_undo").assertDoesNotExist()
    }
}
