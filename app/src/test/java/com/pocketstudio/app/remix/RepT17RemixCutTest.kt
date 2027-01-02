package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    /** The cut screen left while the sound is on its way: the piece is in the workshop all the same, its badge too. */
    @Test
    fun aSendThatLandsOnceTheScreenIsLeftKeepsThePiece() {
        val m = passage()
        m.switchStem(1)
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        val router = sentToAPad(sel)
        assertNotNull(router.state.value.message, router.state.value.landed)
        // The model heard nothing: its screen is gone.
        val there = shelf.pieces("song", 1).single()
        assertEquals(Triple(sel.startFrame, sel.endFrame, true), Triple(there.start, there.end, there.free))
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 3)), there.uses)
        // Heard after all: still one piece.
        m.arrived(sel)
        assertEquals(listOf(there), shelf.pieces("song", 1))
    }

    /** The same, « Un bout » never touched: the workshop has not heard of the song yet. */
    @Test
    fun aSendThatLandsOnceTheScreenIsLeftBringsItsSong() {
        val m = CutModel(
            "song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), onChange = {}, mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson",
        )
        m.stem = VOCALS_STEM
        m.ensureSpan()
        m.switchStem(1)
        val sel = m.spanSelection()!!
        assertEquals(null, shelf.shelf.value.song("song"))
        m.sent(listOf(sel))
        sentToAPad(sel)
        assertEquals("Ma chanson", shelf.shelf.value.song("song")?.title)
        val there = shelf.pieces("song", 1).single()
        assertEquals(Triple(sel.startFrame, sel.endFrame, true), Triple(there.start, there.end, there.free))
        assertEquals(listOf(PieceUse(PieceUse.PAD, pad = 3)), there.uses)
        // Heard after all: still one piece.
        m.arrived(sel)
        assertEquals(listOf(there), shelf.pieces("song", 1))
    }

    /** A song removed from the workshop while its passage was on its way stays out of it. */
    @Test
    fun aSongRemovedMeanwhileStaysOut() {
        val m = passage()
        m.switchStem(1)
        val sel = m.spanSelection()!!
        m.sent(listOf(sel))
        assertTrue(shelf.removeSong("song"))
        sentToAPad(sel)
        assertEquals(null, shelf.shelf.value.song("song"))
    }

    private fun sentToAPad(sel: StemSelection) = StemBoardRouter(
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
        WorkshopTestKit.RouterHost(WorkshopTestKit.project(), shelf), WorkshopTestKit.Edits(), WorkshopTestKit.Player(),
    ).also { it.send(sel, StemDestination.LivePad(3)) }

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

    private val pad = PieceUse(PieceUse.PAD, pad = 3)

    /** The send as the app does it: the router says where it is put, then the screen hears of it. */
    private fun send(m: CutModel): StemSelection = m.spanSelection()!!.also { sel ->
        m.sent(listOf(sel))
        shelf.use("song", sel.stem, sel.startFrame, sel.endFrame, pad)
        m.arrived(sel)
    }

    /** « Annuler » on the banner, as the router does it. */
    private fun undoSend(sel: StemSelection) = shelf.unuse("song", sel.stem, sel.startFrame, sel.endFrame, pad)

    private fun moveEnd(m: CutModel, bars: Int) {
        m.cursor = bars * bar
        m.setEnd()
    }

    private fun bounds(stem: Int) = shelf.pieces("song", stem).map { it.start / bar to it.end / bar }

    @Test
    fun aSendUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        val sel = send(m)
        val sent = shelf.pieces("song", VOCALS_STEM).single()
        assertTrue(sent.free)
        undoSend(sel)
        moveEnd(m, 9)
        val kept = shelf.pieces("song", VOCALS_STEM)
        assertEquals("one piece in the workshop: ${bounds(VOCALS_STEM)}", 1, kept.size)
        assertEquals(m.span!!.start to m.span!!.end, kept.single().let { it.start to it.end })
        assertEquals("the same piece, moved", sent.id to sent.name, kept.single().let { it.id to it.name })
    }

    /** The same, with the cut screen's ↶ in between. */
    @Test
    fun aSendUndoneThenTheCutUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        undoSend(send(m))
        m.undo()
        moveEnd(m, 9)
        assertEquals("one piece in the workshop: ${bounds(VOCALS_STEM)}", 1, shelf.pieces("song", VOCALS_STEM).size)
    }

    /** The passage put by the send itself (it followed from another track), undone: the same. */
    @Test
    fun aPassagePlacedByASendUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        m.switchStem(1)
        undoSend(send(m))
        moveEnd(m, 9)
        assertEquals("one piece on the track: ${bounds(1)}", 1, shelf.pieces("song", 1).size)
        assertEquals("the voice keeps none twice", 1, shelf.pieces("song", VOCALS_STEM).size)
    }

    /** The track had a piece of its own: moving the passage over it, then ↶, then moving that piece, keeps it once. */
    @Test
    fun aPieceSetAsideThenUndoneThenMovedLeavesOnePiece() {
        val m = passage()
        m.switchStem(1)
        moveEnd(m, 7)
        val own = shelf.pieces("song", 1).single()
        m.switchStem(VOCALS_STEM)
        moveEnd(m, 5)
        m.switchStem(1)
        moveEnd(m, 8)
        assertEquals("the piece the track had is set aside", 2, shelf.pieces("song", 1).size)
        m.undo()
        assertEquals("back alone: ${bounds(1)}", listOf(own.id), shelf.pieces("song", 1).map { it.id })
        m.undo()
        moveEnd(m, 9)
        val kept = shelf.pieces("song", 1)
        assertEquals("one piece on the track: ${bounds(1)}", 1, kept.size)
        assertEquals(Triple(own.id, own.name, 9 * bar), kept.single().let { Triple(it.id, it.name, it.end) })
        assertEquals("the voice keeps none twice: ${bounds(VOCALS_STEM)}", 1, shelf.pieces("song", VOCALS_STEM).size)
    }

    /** The promise of before stands: a piece sent and not undone stays, whatever the cut screen does next. */
    @Test
    fun aSendKeptStaysWhateverTheCutDoes() {
        val m = passage()
        send(m)
        val sent = shelf.pieces("song", VOCALS_STEM).single()
        m.undo()
        moveEnd(m, 9)
        val all = shelf.pieces("song", VOCALS_STEM)
        assertEquals(sent, all.single { it.id == sent.id })
        assertEquals(2, all.size)
    }
}
