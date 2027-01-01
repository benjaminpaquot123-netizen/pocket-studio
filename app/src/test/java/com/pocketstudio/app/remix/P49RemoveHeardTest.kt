package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-49, S-39-2: « J'écoute un bout et je touche « Enlever » : c'est ce bout-là qui part, pas un autre coché. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class P49RemoveHeardTest {
    @get:Rule val compose = createComposeRule()

    private lateinit var board: CutTestKit.Board

    /** Four pieces, those of [ticked] ticked, piece [heard] played alone (null: nothing). */
    private fun screen(ticked: List<Int>, heard: Int?): CutModel {
        val cuts = CutTestKit.cuts(4)
        board = CutTestKit.Board(cuts)
        val model = CutTestKit.model(cuts)
        compose.setContent { CutTestKit.Screen(board, model, heightDp = 860) }
        compose.waitForIdle()
        compose.runOnIdle {
            model.pieces.indices.forEach { if ((it in model.chosen) != (it in ticked)) model.choosePieceAt(model.pieces[it].start) }
            model.cursor = 1_000L
            heard?.let {
                val p = model.pieces[it]
                board.state.value = StemBoardState(playing = StemSelection("song", VOCALS_STEM, p.start, p.end), playFrame = (p.start + p.end) / 2)
            }
        }
        compose.waitForIdle()
        assertEquals("ticked", ticked, model.chosen.sorted())
        return model
    }

    private fun remove() {
        compose.onNodeWithTag("cut_remove").performClick()
        compose.waitForIdle()
    }

    @Test
    fun thePieceHeardAloneGoesNotTheTickedOne() {
        val model = screen(ticked = listOf(0, 3), heard = 1)
        val before = model.pieces
        remove()
        assertEquals("piece 2 is heard: it goes", before - before[1], model.pieces)
        assertEquals("pieces 1 and 4 stay ticked", listOf(before[0].start, before[3].start), model.chosen.sorted().map { model.pieces[it].start })
        assertEquals("what is gone is not heard any more", null, board.state.value.playing)
    }

    /** The screen says it before the touch: the button names the piece heard, and says no such thing otherwise. */
    @Test
    fun theButtonSaysBeforehandWhichPieceGoes() {
        screen(ticked = listOf(0, 3), heard = 1)
        val named = hasText("bout 2", substring = true, ignoreCase = true) and (hasTestTag("cut_remove") or hasAnyAncestor(hasTestTag("cut_remove")))
        assertEquals("« Enlever » names piece 2", 1, compose.onAllNodes(named, useUnmergedTree = true).fetchSemanticsNodes().size)
        compose.runOnIdle { board.state.value = StemBoardState() }
        compose.waitForIdle()
        assertEquals("nothing heard, no piece named", 0, compose.onAllNodes(named, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun controlNothingHeardTheTickedOnesGo() {
        val model = screen(ticked = listOf(0, 3), heard = null)
        val before = model.pieces
        remove()
        assertEquals(listOf(before[1], before[2]), model.pieces)
    }

    /** Listening to a piece must not push the page: the button that names it stays as tall as its neighbours. */
    @Test
    fun listeningToAPieceMovesNothingOnThePage() {
        screen(ticked = listOf(0, 3), heard = null)
        val watched = listOf("cut_start", "cut_remove", "cut_count")
        fun places() = watched.map { compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }
        val quiet = places()
        val piece = 192_000L
        compose.runOnIdle { board.state.value = StemBoardState(playing = StemSelection("song", VOCALS_STEM, piece, 2 * piece), playFrame = piece + 9_000) }
        compose.waitForIdle()
        assertEquals("the page while piece 2 is heard", quiet, places())
    }

    /** The short name on the screen, the whole sentence for the screen reader. */
    @Test
    fun theButtonIsSpokenInFull() {
        screen(ticked = listOf(0, 3), heard = 1)
        compose.onNodeWithTag("cut_remove").assertContentDescriptionEquals("Enlever le bout 2")
    }
}
