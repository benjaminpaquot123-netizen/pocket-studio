package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.AutoCut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/** C18-remix-178: « Le dernier geste gagne : « Début ici », « Fin ici » et « Couper ici » agissent à la ligne que je viens de poser, sinon là où ça joue. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t39LineHeardTest {
    @get:Rule val compose = createComposeRule()

    private lateinit var model: CutModel
    private lateinit var board: CutTestKit.Board

    private fun open(mode: AutoCut) {
        val cuts = CutTestKit.cuts(4)
        board = CutTestKit.Board(cuts)
        model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = mode).also { it.stem = VOCALS_STEM }
        compose.setContent { CutTestKit.Screen(board, model, heightDp = 860) }
        compose.waitForIdle()
    }

    private fun touchWaveAt(part: Float): Long {
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(width * part, centerY)) }
        compose.waitForIdle()
        return model.cursor
    }

    /** Four pieces, the third one heard; a touch on the curve puts the orange line in another piece, then « Couper ici ». */
    @Test
    fun cutHereCutsAtTheLineJustPlaced() {
        open(AutoCut.Phrases)
        compose.runOnIdle {
            val third = model.pieces[2]
            board.state.value = StemBoardState(playing = StemSelection("song", VOCALS_STEM, third.start, third.end), playFrame = (third.start + third.end) / 2)
        }
        compose.waitForIdle()
        val before = model.pieces
        val line = touchWaveAt(0.06f)
        val touched = before.indexOfFirst { line in it.start until it.end }
        assertTrue("the touch put the line in another piece than the one heard ($touched)", touched >= 0 && touched != 2)
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        val cutPiece = before.indexOfFirst { it !in model.pieces }
        assertEquals("the line is in piece ${touched + 1}, « Couper ici » cut the one heard", touched, cutPiece)
    }

    /** « Un bout »: « Début ici » plays the piece by itself; the line then placed further on, « Fin ici ». */
    private fun endAfterTheLine(playing: Boolean): Pair<Long, Long> {
        open(AutoCut.Selection)
        touchWaveAt(0.2f)
        compose.onNodeWithTag("cut_start").performClick()
        compose.waitForIdle()
        val start = model.span!!.start
        assertTrue("« Début ici » is heard at once", board.state.value.playing != null)
        compose.runOnIdle { if (playing) board.state.value = board.state.value.copy(playFrame = start + 12_000L) else board.stop() }
        compose.waitForIdle()
        val line = touchWaveAt(0.8f)
        assertTrue("the line is well after « Début »", line > start + 96_000L)
        compose.onNodeWithTag("cut_end").performClick()
        compose.waitForIdle()
        return line to model.span!!.end
    }

    @Test
    fun controlEndHereTakesTheLineOnceTheSoundIsOver() {
        val (line, end) = endAfterTheLine(playing = false)
        assertTrue("line $line, « Fin » $end", abs(end - line) <= 24_000L)
    }

    @Test
    fun endHereTakesTheLineJustPlacedWhileThePieceIsHeard() {
        val (line, end) = endAfterTheLine(playing = true)
        assertTrue("the line was put at $line, « Fin » went to $end, where the sound was", abs(end - line) <= 24_000L)
    }
}
