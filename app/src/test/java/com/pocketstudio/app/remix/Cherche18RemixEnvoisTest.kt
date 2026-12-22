package com.pocketstudio.app.remix

import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PieceUse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** CHERCHE-18, zone remix (red tests, nothing repaired): pieces of the cut screen sent to the pads, the song, the Live. */
class Cherche18RemixEnvoisTest {
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private fun sel(i: Int) = StemSelection("a", VOCALS_STEM, i * 48_000L, (i + 1) * 48_000L)

    private fun router(host: StemBoardHost) = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())

    @Test
    fun anUpdateNeverCoversAnotherSoundOnThePad() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 1)
        val piece = store.pieces("a").first()
        store.use("a", piece.stem, piece.start, piece.end, PieceUse(PieceUse.PAD, pad = 4))
        // Another project (or the same one since): pad 5 holds something else, recorded by the user.
        val p = WorkshopTestKit.project("zz").let { it.copy(live = it.live.withAt(4, LiveClip("mine.wav", "Mon solo"))) }
        val host = WorkshopTestKit.RouterHost(p, store)
        router(host).send(StemSelection("a", piece.stem, piece.start, piece.end), StemDestination.LivePads(listOf(4)))
        assertEquals("« Mon solo » was covered without asking", "mine.wav", host.p.live.at(4)?.file)
    }

    @Test
    fun morePiecesThanEmptyPadsAsksForAllTheOnesLeft() {
        // 14 live pads used: two empty, five pieces ticked.
        var p = WorkshopTestKit.project("a")
        for (i in 0 until 14) p = p.copy(live = p.live.withAt(i, LiveClip("s$i.wav", "Son $i")))
        val host = WorkshopTestKit.RouterHost(p)
        val r = router(host)
        r.sendPieces((0 until 5).map(::sel), StemDestination.Pad())
        assertEquals(2, host.livePuts.size)
        val pick = r.state.value.pick
        assertNotNull(pick)
        assertEquals("the pieces asked for: the three without a pad", 3, pick!!.sels.size)
    }

    @Test
    fun severalPiecesInTheSongCanBeTakenBackAndSayWhereInTheWorkshop() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store)
        val r = router(host)
        val sels = store.pieces("a").map { StemSelection("a", it.stem, it.start, it.end) }
        // One piece: « Annuler » on the message, « Refrain » on the shelf.
        r.send(sels[0], StemDestination.Track())
        assertNotNull(r.state.value.landed)
        assertTrue(store.pieces("a")[0].uses.isNotEmpty())
        r.sendPieces(sels.drop(1), StemDestination.Track())
        assertTrue("the workshop does not say the two pieces are in the song", store.pieces("a").drop(1).all { it.uses.isNotEmpty() })
        assertNotNull("no « Annuler » for several pieces", r.state.value.landed)
    }

    @Test
    fun undoAfterSeveralPiecesTakesThemAllBack() {
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"))
        val r = router(host)
        r.sendPieces((0 until 4).map(::sel), StemDestination.Pad())
        assertEquals(4, host.livePuts.size)
        if (r.state.value.landed == null) return
        r.undoLast()
        assertEquals("« Annuler » under « 4 bouts » took one back", 4, host.undos)
    }
}
