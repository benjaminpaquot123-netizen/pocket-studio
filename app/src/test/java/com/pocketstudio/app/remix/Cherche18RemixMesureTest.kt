package com.pocketstudio.app.remix

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CHERCHE-18, zone remix (red tests, nothing repaired): a piece sent « Dans le morceau » of a song that comes in later. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMesureTest {
    @Test
    fun aPieceSentToATrackLandsWhereTheSongPlaysIt() {
        val base = WorkshopTestKit.project("song")
        // The song comes in at bar 5 of the project (its step 64): the piece at 2 s is heard at bar 6.
        val host = WorkshopTestKit.RouterHost(base.copy(remix = base.remix.copy(atStep = 64)))
        val router = StemBoardRouter(CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        router.send(StemSelection("song", 3, 96_000, 192_000), StemDestination.Track())
        assertEquals("the new track starts (step of the project)", listOf(64 + 16), host.steps.toList())
    }
}
