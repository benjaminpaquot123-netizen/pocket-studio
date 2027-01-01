package com.pocketstudio.app.remix

import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PieceUse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** C18-remix-11 and C18-remix-12: an update asks before covering another sound, a batch asks for every piece left. */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
class C18t03EnvoisTest {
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

    /** Its own sound is brought up to date without a question; the other pad stays, said. */
    @Test
    fun anUpdateReplacesItsOwnPadsOnly() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 1)
        val piece = store.pieces("a").first()
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz"), store)
        val r = router(host)
        r.send(sel, StemDestination.LivePad(4))
        r.send(sel, StemDestination.LivePad(6))
        host.p = host.p.copy(live = host.p.live.withAt(6, LiveClip("mine.wav", "Mon solo")))
        host.livePuts.clear()
        r.send(sel, StemDestination.LivePads(listOf(4, 6)))
        assertEquals(listOf(4), host.livePuts.map { it.first })
        assertEquals("mine.wav", host.p.live.at(6)?.file)
        val said = r.state.value.message!!
        assertTrue(said, "pad A5" in said && "Le pad A7 tient maintenant « Mon solo »" in said)
        assertEquals(1, r.state.value.pick?.sels?.size)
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
        val asked = r.state.value.pick?.sels?.size ?: 0
        val said = r.state.value.message
        assertTrue("three pieces without a pad: $asked asked for, said: $said", asked == 3 || said?.contains("3") == true)
    }
}
