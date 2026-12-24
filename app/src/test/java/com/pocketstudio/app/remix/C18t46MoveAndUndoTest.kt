package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-AILLEURS, points 09c and 09g: « Découper », the menu after ↶ and the ticks during one move. */
class C18t46MoveAndUndoTest {
    private val one = 24_000L // 120 BPM at 48 kHz

    private fun model() = CutModel("song", 60 * one, 120.0, 0.0, SongCuts(), mode = AutoCut.Phrases).apply { magnet = CutMagnet.Free }

    private fun auto(m: CutModel, mode: AutoCut, bouts: List<LongRange>) {
        // As the screen's menu does (CutScreen): the mode, then its cuts.
        m.mode = mode
        m.applyAuto(mode, 0, 16 * one, bouts)
    }

    private val phrases = listOf(0L until 8 * one, 8 * one until 16 * one)
    private val attacks = (0 until 16).map { it * one until (it + 1) * one }

    @Test
    fun undoGivesTheMenuTheModeOfThePiecesShown() {
        val m = model()
        auto(m, AutoCut.Phrases, phrases)
        val before = m.pieces
        auto(m, AutoCut.Attacks, attacks)
        m.undo()
        assertEquals("the phrases' pieces are back", before, m.pieces)
        assertEquals("what « Coupes : » says of them", AutoCut.Phrases, m.mode)
    }

    @Test
    fun controlTheMenuSaysTheModeJustAsked() {
        val m = model()
        auto(m, AutoCut.Phrases, phrases)
        auto(m, AutoCut.Attacks, attacks)
        assertEquals(AutoCut.Attacks, m.mode)
        assertEquals(17, m.pieces.size)
    }

    /** A (beats 0 to 8) ticked, B (8 to 9) not. */
    private fun oneTicked() = model().apply {
        cutHere(8 * one); cutHere(9 * one)
        chooseNone()
        toggleChosen(0)
        assertEquals(listOf(0), chosen)
    }

    private fun CutModel.chooseNone() = chosen.toList().forEach { toggleChosen(it) }

    @Test
    fun aLineMovedAndBroughtBackTicksNothingNew() {
        val m = oneTicked()
        assertEquals(true, m.beginMove(8 * one, 1_000))
        m.moveTo(5 * one)
        m.moveTo(8 * one)
        m.endMove()
        assertEquals("the pieces are where they were", 8 * one, m.pieces[0].end)
        assertEquals("only A is ticked, as before the move", listOf(0), m.chosen)
    }

    @Test
    fun controlALineMovedALittleAndBroughtBackTicksNothingNew() {
        val m = oneTicked()
        assertEquals(true, m.beginMove(8 * one, 1_000))
        m.moveTo(8 * one - 3_000)
        m.moveTo(8 * one)
        m.endMove()
        assertEquals(listOf(0), m.chosen)
    }
}
