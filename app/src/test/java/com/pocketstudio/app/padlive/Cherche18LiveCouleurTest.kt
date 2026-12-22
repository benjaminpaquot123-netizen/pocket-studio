package com.pocketstudio.app.padlive

import com.pocketstudio.app.remix.pieceColor
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: the colour given to a piece in the workshop, seen on Pad Live's pads. */
class Cherche18LiveCouleurTest {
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
}
