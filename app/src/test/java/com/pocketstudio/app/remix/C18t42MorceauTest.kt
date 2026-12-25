package com.pocketstudio.app.remix

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Lot C18T-42: several pieces put in the song carry the same mark as a single one. */
class C18t42MorceauTest {
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private fun router(host: StemBoardHost) = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())

    @Test
    fun severalPiecesInTheSongSayWhereInTheWorkshop() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store)
        val r = router(host)
        val sels = store.pieces("a").map { StemSelection("a", it.stem, it.start, it.end) }
        // One piece: the shelf says where it is.
        r.send(sels[0], StemDestination.Track())
        assertTrue(store.pieces("a")[0].uses.isNotEmpty())
        r.sendPieces(sels.drop(1), StemDestination.Track())
        assertTrue("the workshop does not say the two pieces are in the song", store.pieces("a").drop(1).all { it.uses.isNotEmpty() })
    }
}
