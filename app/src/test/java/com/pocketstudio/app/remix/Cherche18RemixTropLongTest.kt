package com.pocketstudio.app.remix

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone remix (red tests, nothing repaired): a piece too long, refused with the words of another place. */
class Cherche18RemixTropLongTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private fun said(dest: StemDestination): String {
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"))
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        r.send(StemSelection("a", VOCALS_STEM, 0L, 130L * StemSelection.SAMPLE_RATE), dest)
        return r.state.value.message.orEmpty()
    }

    @Test
    fun theLibraryNeverSpeaksOfAPad() {
        val said = said(StemDestination.Mine)
        assertFalse("« Ma bibliothèque » asked, the answer: $said", said.contains("pad"))
    }

    @Test
    fun control_aPadSaysItIsTooLongForAPad() {
        assertTrue(said(StemDestination.Pad()).contains("Trop long pour un pad"))
    }
}
