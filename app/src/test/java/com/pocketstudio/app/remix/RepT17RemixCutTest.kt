package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-T17-REMIX: a passage sent from the cut screen, refused (COUPE-ENVOI) or undone (COUPE-DOUBLE). */
class RepT17RemixCutTest {
    private val bar = 4 * 24_000L
    private val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("rep-t17").toFile())
    private var written = 0

    private fun passage() = CutModel(
        "song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), onChange = { written++ }, mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson",
    ).apply {
        stem = VOCALS_STEM
        ensureSpan()
        cursor = 6 * bar
        setEnd()
    }

    // --- COUPE-ENVOI: « Quand un envoi est refusé, rien ne bouge : le passage de la piste que je regardais n'est pas posé » ---

    @Test
    fun aRefusedSendPutsNothingOnTheTrackLookedAt() {
        val m = passage()
        val mine = m.span!!
        m.switchStem(1)
        val before = written
        // Refused (« Patiente un instant… »): « arrived » never comes.
        m.sent(listOf(m.spanSelection()!!))
        assertTrue("the track looked at got a piece", shelf.pieces("song", 1).isEmpty())
        assertEquals("the project was written", before, written)
        // The passage is still the one of its own track, followed here.
        m.switchStem(VOCALS_STEM)
        assertEquals(mine, m.span)
    }

    /** Once it did land, the passage is that track's piece, let go, even if the screen shows another track by then. */
    @Test
    fun anAcceptedSendKeepsThePieceOnItsTrack() {
        val m = passage()
        val mine = m.span!!
        m.switchStem(1)
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        m.switchStem(2)
        // The router says where it is put before the screen hears of it: the badge waits for its piece.
        shelf.use("song", 1, sel.startFrame, sel.endFrame, PieceUse(PieceUse.PAD, pad = 3))
        m.arrived(sel)
        val there = shelf.pieces("song", 1).single()
        assertEquals(Triple(mine.start, mine.end, true), Triple(there.start, there.end, there.free))
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 3)), there.uses)
        assertEquals("only the track sent has a piece more", 0, shelf.pieces("song", 2).size)
    }

    /** « Annuler » before the screen heard of it: no badge left waiting. */
    @Test
    fun anUndoneSendLeavesNoBadgeWaiting() {
        val m = passage()
        m.switchStem(1)
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        val use = PieceUse(PieceUse.PAD, pad = 3)
        shelf.use("song", 1, sel.startFrame, sel.endFrame, use)
        shelf.unuse("song", 1, sel.startFrame, sel.endFrame, use)
        m.arrived(sel)
        assertTrue(shelf.pieces("song", 1).single().uses.isEmpty())
    }

    // --- COUPE-DOUBLE: « Quand j'annule un envoi puis que je déplace le morceau, l'atelier n'en garde pas deux » ---

    @Test
    fun aSendUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        m.arrived(sel)
        assertTrue(shelf.pieces("song", VOCALS_STEM).single().free)
        m.undo()
        m.cursor = 9 * bar
        m.setEnd()
        val kept = shelf.pieces("song", VOCALS_STEM)
        assertEquals("one piece in the workshop: ${kept.map { it.start / bar to it.end / bar }}", 1, kept.size)
        assertEquals(m.span!!.start to m.span!!.end, kept.single().let { it.start to it.end })
    }

    /** The passage put by the send itself (it followed from another track), undone: the same. */
    @Test
    fun aPassagePlacedByASendUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        m.switchStem(1)
        m.cursor = 7 * bar
        m.setEnd()
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        m.arrived(sel)
        m.undo()
        m.cursor = 9 * bar
        m.setEnd()
        assertEquals(1, shelf.pieces("song", 1).size)
        assertNull("the voice keeps none twice", shelf.pieces("song", VOCALS_STEM).drop(1).firstOrNull())
    }
}
