package com.pocketstudio.app.padlive

import com.pocketstudio.app.remix.pieceColor
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadChallenge
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-live-65: the colour given to a piece in the workshop, seen on Pad Live's pads. */
class C18t15ColourTest {
    private fun shown(clip: LiveClip) = padColors(LivePads().with(0, clip), 0, null)[0]

    /** Witness: a sound without a colour of its own is shown as on the other pad pages. */
    @Test
    fun aSoundWithoutAColourLooksTheSameEverywhere() {
        val clip = LiveClip("l.wav", "Voix 1")
        assertEquals(livePadColor(clip, 0), shown(clip))
    }

    @Test
    fun aPieceKeepsItsColourOnPadLive() {
        val clip = LiveClip("l.wav", "Voix 1", color = 3)
        assertEquals(pieceColor(3), livePadColor(clip, 0))  // what « Gros pads » shows
        assertEquals(pieceColor(3), shown(clip))
    }

    /** Two « coup » pads of the challenge cut from pieces of one colour: each dot still names its pad. */
    @Test
    fun markedPadsOfOneColourAreToldApart() {
        var pads = LivePads()
        for (slot in 0..3) pads = pads.with(slot, LiveClip("p$slot.wav", "Voix $slot", 1, oneShot = true, color = 3))
        val c = PadChallenge.make(2, listOf(0, 1), 120.0)!!
        val shown = padColors(pads, 0, c)
        assertEquals(3, setOf(shown[0], shown[1], shown[2]).size)
        assertEquals("a pad out of the rhythm keeps its own", pieceColor(3), shown[2])
        assertEquals(pieceColor(3), shown[3])
    }

    /** The rhythm's piece keeps its colour when no other pad shows it. */
    @Test
    fun aMarkedPieceAloneInItsColourKeepsIt() {
        val pads = LivePads().with(0, LiveClip("a.wav", "Voix 1", 1, oneShot = true, color = 3)).with(1, LiveClip("b.wav", "Voix 2", 1, oneShot = true, color = 4))
        val shown = padColors(pads, 0, PadChallenge.make(2, listOf(0, 1), 120.0))
        assertEquals(listOf(pieceColor(3), pieceColor(4)), listOf(shown[0], shown[1]))
    }
}
