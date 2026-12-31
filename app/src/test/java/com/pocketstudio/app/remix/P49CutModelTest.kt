package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-49: a refused send, « Annuler » from another track, a bar put back, a very short song. */
class P49CutModelTest {
    private val bar = 4 * 24_000L
    private val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("p49").toFile())

    private fun model(cuts: SongCuts = SongCuts("song"), frames: Long = BoardTestKit.FRAMES, firstBeat: Double = 0.0, mode: AutoCut = AutoCut.Selection) =
        CutModel("song", frames, 120.0, firstBeat, cuts, mode = mode, shelf = shelf, title = "Ma chanson")

    private fun moveEnd(m: CutModel, bars: Int) {
        m.cursor = bars * bar
        m.setEnd()
    }

    private fun bounds(stem: Int) = shelf.pieces("song", stem).map { it.start / bar to it.end / bar }

    // --- S-coupe-2 ------------------------------------------------------------------------------

    /** The bass was only looked at: the screen placed its two bars there by itself, on the very bars of the voice's passage. */
    @Test
    fun aRefusedSendFromATrackWhoseOwnBarsAreTheSamePutsNothingThere() {
        val m = model()
        m.stem = 1
        m.ensureSpan()
        m.stem = VOCALS_STEM
        m.ensureSpan()
        moveEnd(m, 6)
        moveEnd(m, 2)
        m.switchStem(1)
        assertTrue("nothing on the bass yet", shelf.pieces("song", 1).isEmpty())
        // Refused (« Patiente un instant… »): « arrived » never comes.
        m.sent(listOf(m.spanSelection()!!))
        assertEquals("a refused send put a piece on the bass", emptyList<Pair<Long, Long>>(), bounds(1))
    }

    /** The same once it did land: it is the track's piece, let go. */
    @Test
    fun anAcceptedSendOfBarsPlacedByTheScreenKeepsThePiece() {
        val m = model()
        m.stem = 1
        m.ensureSpan()
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        shelf.use("song", 1, sel.startFrame, sel.endFrame, com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.PAD, pad = 3))
        m.arrived(sel)
        assertEquals("sent, so in the workshop, let go", listOf(true), shelf.pieces("song", 1).map { it.free })
    }

    // --- S-coupe-3 ------------------------------------------------------------------------------

    /** The bass's own piece was set aside by the voice's passage; « Annuler » from [from]; back on the bass, it is moved. */
    private fun undoneFrom(from: Int, times: Int) {
        val m = model()
        m.stem = VOCALS_STEM
        m.ensureSpan()
        moveEnd(m, 6)
        m.switchStem(1)
        moveEnd(m, 7)
        val own = shelf.pieces("song", 1).single()
        m.switchStem(VOCALS_STEM)
        moveEnd(m, 5)
        m.switchStem(1)
        moveEnd(m, 8)
        assertEquals("the bass's piece is set aside", 2, shelf.pieces("song", 1).size)
        m.switchStem(from)
        repeat(times) { m.undo() }
        if (m.stem != 1) m.switchStem(1)
        moveEnd(m, 9)
        moveEnd(m, 10)
        assertTrue("the bass's piece twice, « Annuler » from track $from: ${bounds(1)}", shelf.pieces("song", 1).count { it.name == own.name } == 1)
        assertEquals("the bass's pieces, « Annuler » from track $from: ${bounds(1)}", if (times == 1) 2 else 1, shelf.pieces("song", 1).size)
    }

    // --- S-46-4 ---------------------------------------------------------------------------------

    @Test
    fun aBarOfThePieceMovedThenPutBackIsNoUndoStep() {
        val m = model()
        m.ensureSpan()
        moveEnd(m, 6)
        val span = m.span!!
        val steps = m.undoCount
        assertTrue(m.beginMove(span.end, 1_000))
        m.moveTo(8 * bar)
        m.moveTo(span.end)
        m.endMove()
        assertEquals("the piece is where it was", span, m.span)
        assertEquals("↶ counts a step for nothing", steps, m.undoCount)
    }

    /** The same over a track whose passage only followed: it follows still, and the track's own piece is not set aside. */
    @Test
    fun aBarOfAPassageLookedAtMovedThenPutBackLeavesTheTrackAlone() {
        val m = model()
        m.ensureSpan()
        moveEnd(m, 6)
        m.switchStem(1)
        val steps = m.undoCount
        assertTrue(m.beginMove(6 * bar, 1_000))
        m.moveTo(8 * bar)
        m.moveTo(6 * bar)
        m.endMove()
        assertEquals("↶ counts a step for nothing", steps, m.undoCount)
        assertEquals("a piece was put on the track looked at", emptyList<Pair<Long, Long>>(), bounds(1))
    }

    // --- S-09-6 ---------------------------------------------------------------------------------

}
