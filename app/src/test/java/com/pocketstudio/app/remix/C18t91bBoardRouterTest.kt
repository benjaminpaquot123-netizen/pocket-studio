package com.pocketstudio.app.remix

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-91B: what the stem board says about bars of three beats, a sound being prepared and the free pads. */
class C18t91bBoardRouterTest {
    private class Host(p: Project, private val busy: Boolean = false, private val kit: WorkshopTestKit.RouterHost = WorkshopTestKit.RouterHost(p)) :
        StemBoardHost by kit {
        override fun busy() = busy
    }

    private fun router(p: Project, busy: Boolean = false) =
        StemBoardRouter(CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), Host(p, busy), WorkshopTestKit.Edits(), WorkshopTestKit.Player())

    private fun beats(n: Double) = StemSelection("a", VOCALS_STEM, 0, (n * 24_000).toLong())

    /** 178: five beats in 3/4 loop over two bars (six beats): nothing is cut, nothing says so. */
    @Test
    fun fiveBeatsInThreeFourAreNotSaidCut() {
        val r = router(Project(beatsPerBar = 3))
        r.send(beats(5.0), StemDestination.LivePad(0))
        assertFalse(r.state.value.message!!, "Coupé" in r.state.value.message!!)
    }

    @Test
    fun control_fiveBeatsInFourFourAreSaidCut() {
        val r = router(Project())
        r.send(beats(5.0), StemDestination.LivePad(0))
        assertTrue(r.state.value.message!!, "la boucle dure 4 temps" in r.state.value.message!!)
    }

    /** 144: a sound is being prepared: the piece asked for waits its turn, and it is said. */
    @Test
    fun aPieceAskedForWhileASoundIsPreparedAsksToWait() {
        val said = mutableListOf<String>()
        var given = 0
        router(Project(), busy = true).pieceSound(beats(4.0), { _, _ -> given++ }, { said += it })
        assertEquals(listOf("Patiente un instant, un son est en cours de préparation."), said)
        assertEquals(0, given)
    }

    @Test
    fun control_aPieceAskedForAtRestIsGiven() {
        var given = 0
        router(Project()).pieceSound(beats(4.0), { _, _ -> given++ }, { })
        assertEquals(1, given)
    }

    private fun kitOn(lanes: IntRange) = Project(
        drums = lanes.fold(DrumPattern(steps = 16)) { d, lane -> d.withSample(lane, PadSample("s$lane.wav", "Son $lane")).toggle(lane, 4) },
        remix = Remix("a", "Ma chanson", songBpm = 120.0),
    )

    private fun refusal(p: Project): String = router(p).run { chop("a", VOCALS_STEM, 8); state.value.message.orEmpty() }

    /** 467: pads 9 to 16 are used, 1 to 8 are empty: the message names the pads it means. */
    @Test
    fun theRefusalNamesPadsNineToSixteen() {
        val said = refusal(kitOn(8..15))
        assertFalse(said, "Tous les pads" in said)
        assertTrue(said, "9 à 16" in said)
        assertTrue(said, "vide un de ces pads" in said)
    }

    /** 467: done as said (a pad from 9 to 16 emptied), the voice is cut; pads 1 to 8 are as they were. */
    @Test
    fun aPadFromNineToSixteenEmptiedLiftsTheRefusal() {
        val p = kitOn(0..15)
        assertTrue(refusal(p), "9 à 16" in refusal(p))
        val lanes = p.drums.lanes.toMutableList().also { it[9] = it[9].copy(sample = null, hits = sortedMapOf()) }
        assertFalse(refusal(p.copy(drums = p.drums.copy(lanes = lanes))), "vide un de ces pads" in refusal(p.copy(drums = p.drums.copy(lanes = lanes))))
        assertEquals(listOf(9), StemRouting.freePads(p.copy(drums = p.drums.copy(lanes = lanes))))
    }
}
