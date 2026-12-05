package com.pocketstudio.app.session

import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot RESTES-C (REVIEW.md phase 32): `PadClock`, the live pads' beat clock, had no test of its own. */
class PadClockTest {
    private val sec = 1_000_000_000L
    private val none = List(LivePads.ALL) { 0 }
    private val clips = List<LiveClip?>(LivePads.ALL) { LiveClip(file = "a.wav", name = "Boucle", beats = 4) }
    private fun playing(vararg pads: Int) = List(LivePads.ALL) { if (it in pads) 2 else 0 }

    @Test
    fun stoppedItShowsNoBeat() {
        val c = PadClock()
        c.tick(sec, -1, none, clips, 120.0, 4)
        assertEquals(-1.0, c.beat(), 0.0)
        assertEquals(0f, c.position(0, 4), 0f)
        assertEquals(1f, c.waitLeft(4, 4), 0f)
    }

    @Test
    fun itFollowsTheTransportAtItsTempo() {
        val c = PadClock()
        c.tick(sec, 8, none, clips, 120.0, 4)  // step 8 = beat 2
        assertEquals(2.0, c.beat(), 1e-9)
        c.tick(sec + sec / 2, 8, none, clips, 120.0, 4)  // half a second at 120 = one beat on
        assertEquals(3.0, c.beat(), 1e-9)
        assertEquals(0.25f, c.waitLeft(4, 4), 1e-6f)
    }

    @Test
    fun aTempoChangeKeepsTheBeatWhereItWas() {
        val c = PadClock()
        c.tick(sec, 0, none, clips, 120.0, 4)
        c.tick(2 * sec, 4, none, clips, 60.0, 4)  // beat 2 at 120, then 60
        val at = c.beat()
        c.tick(3 * sec, 4, none, clips, 60.0, 4)
        assertEquals(at + 1.0, c.beat(), 1e-9)
    }

    @Test
    fun aPadLaunchedAloneStartsItsOwnClockAtBeatZero() {
        val c = PadClock()
        c.tick(sec, -1, playing(3), clips, 120.0, 4)
        assertEquals(0.0, c.beat(), 1e-9)
        c.tick(sec + sec / 2, -1, playing(3), clips, 120.0, 4)  // one beat on
        assertEquals(0.25f, c.position(3, 4), 1e-6f)
        // Everything stopped: no beat any more, and the next launch starts over at 0.
        c.tick(2 * sec, -1, none, clips, 120.0, 4)
        assertEquals(-1.0, c.beat(), 0.0)
        c.stop()
        c.tick(5 * sec, -1, playing(1), clips, 120.0, 4)
        assertEquals(0.0, c.beat(), 1e-9)
    }
}
