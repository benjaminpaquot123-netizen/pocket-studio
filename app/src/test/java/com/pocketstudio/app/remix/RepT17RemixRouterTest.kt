package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-T17-REMIX: what the board says when a piece is put (T17-105) or listened to (T17-100). */
class RepT17RemixRouterTest {
    private class Host(val base: WorkshopTestKit.RouterHost = WorkshopTestKit.RouterHost(WorkshopTestKit.project())) : StemBoardHost by base {
        var step = -1
        var paused = 0
        val pads = mutableListOf<PadCut>()
        override fun songStepNow() = step
        override fun pauseMusic() { paused++; step = -1 }
        override suspend fun putOnPads(cuts: List<PadCut>) { pads += cuts }
    }

    private fun router(host: StemBoardHost, edits: StemEdits = WorkshopTestKit.Edits()) =
        StemBoardRouter(CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), host, edits, WorkshopTestKit.Player())

    /** [beats] beats of the voice at 120 BPM. */
    private fun beats(beats: Double) = StemSelection("a", VOCALS_STEM, 0, (beats * 24_000).toLong())

    // --- T17-105: « Une phrase de 4 s posée joue entière, ou un message dit qu'elle est coupée à la mesure » ---

    @Test
    fun aPhraseLongerThanItsPadsLoopIsSaidCut() {
        val r = router(Host())
        r.send(beats(5.0), StemDestination.LivePad(0))
        val said = r.state.value.message!!
        assertTrue(said, said.endsWith("Coupé à la mesure : la boucle dure 4 temps, la fin du bout ne s'entend pas."))
        assertNotNull("« Voir » and « Annuler » stay", r.state.value.landed)
    }

    @Test
    fun aPhraseThatPlaysWholeSaysNothingMore() {
        val r = router(Host())
        for (n in listOf(8.0, 7.0, 8.1)) {
            r.send(beats(n), StemDestination.LivePad(0))
            assertFalse(r.state.value.message!!, "Coupé" in r.state.value.message!!)
        }
        // An audio track plays the whole piece, whatever its length.
        r.send(beats(5.0), StemDestination.Track())
        assertFalse(r.state.value.message!!, "Coupé" in r.state.value.message!!)
    }

    @Test
    fun aPhraseLongerThanItsRemixCellIsSaidCut() {
        val r = router(Host())
        r.send(beats(5.0), StemDestination.Live)
        val said = r.state.value.message!!
        assertTrue(said, said.endsWith("Coupé à la mesure : la boucle dure 4 temps, la fin du bout ne s'entend pas."))
    }

    /** A retouched piece brought up to date on the pads it already sat on. */
    @Test
    fun aPhraseUpdatedOnItsPadsIsSaidCutToo() {
        val r = router(Host())
        r.send(beats(5.0), StemDestination.LivePads(listOf(0, 1)))
        val said = r.state.value.message!!
        assertTrue(said, said.endsWith("Coupé à la mesure : la boucle dure 4 temps, la fin du bout ne s'entend pas."))
        r.send(beats(8.0), StemDestination.LivePads(listOf(0)))
        assertFalse(r.state.value.message!!, "Coupé" in r.state.value.message!!)
    }

    // --- T17-100: « « Usa » (Poser) ne coupe pas la musique, ou l'écran le dit » ---

    @Test
    fun listeningSaysTheMusicPaused() {
        val host = Host().apply { step = 5 }
        val r = router(host)
        r.play(beats(4.0))
        assertEquals(1, host.paused)
        assertEquals("Musique en pause pour écouter ce bout : relance-la avec ▶.", r.state.value.message)
    }

    @Test
    fun listeningWithNoMusicSaysNothing() {
        val r = router(Host())
        r.play(beats(4.0))
        assertNull(r.state.value.message)
    }

    /** The piece just put keeps its « Voir » and « Annuler ». */
    @Test
    fun theLastPutKeepsItsBanner() {
        val host = Host()
        val r = router(host)
        r.send(beats(4.0), StemDestination.LivePad(0))
        val put = r.state.value.message!!
        host.step = 5
        r.play(beats(4.0))
        assertEquals("$put\nMusique en pause pour écouter ce bout : relance-la avec ▶.", r.state.value.message)
        assertNotNull(r.state.value.landed)
    }

    @Test
    fun puttingAPieceNeverPausesTheMusic() {
        val host = Host().apply { step = 5 }
        router(host).run {
            send(beats(4.0), StemDestination.LivePad(0))
            send(beats(4.0), StemDestination.Track())
            send(beats(4.0), StemDestination.Live)
        }
        assertEquals(0, host.paused)
    }
}
