package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot REP-PAQUET-56: « Un bout » sent from the track the screen opened on is in the workshop at once; from a track only looked at, once it landed. */
class RepPaquet56CutTest {
    private val bar = 4 * 24_000L
    private val shelf = CutShelfStore(java.nio.file.Files.createTempDirectory("rep56").toFile())

    private fun model() = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson").apply { ensureSpan() }

    private fun sendRefused(m: CutModel) = m.sent(listOf(m.spanSelection()!!))

    private fun count(stem: Int) = shelf.pieces("song", stem).size

    @Test
    fun refusedTwiceOnTheTrackOpenedItIsThereOnce() {
        val m = model()
        sendRefused(m)
        assertEquals("sent, so in the workshop", 1, count(VOCALS_STEM))
        sendRefused(m)
        assertEquals("sent again: still once", 1, count(VOCALS_STEM))
    }

    /** The bass looked at, then back: the voice is the track worked on, not one only looked at. */
    @Test
    fun backOnTheTrackOpenedItIsStillThereOnce() {
        val m = model()
        m.switchStem(1)
        m.switchStem(VOCALS_STEM)
        sendRefused(m)
        assertEquals("sent from the voice", 1, count(VOCALS_STEM))
        assertEquals("nothing on the bass", 0, count(1))
    }

    /** The screen's own bars are the same on both tracks (none was moved): the bass is only looked at all the same, and the voice is not. */
    @Test
    fun refusedFromATrackOnlyLookedAtPutsNothingThere() {
        val m = model()
        m.switchStem(1)
        m.ensureSpan()
        sendRefused(m)
        assertEquals("nothing on the bass", 0, count(1))
        // From track to track: still only looked at.
        m.switchStem(2)
        sendRefused(m)
        assertEquals("nothing on the rest", 0, count(2))
    }

    /** The voice left before its first bars were placed: the bass is only looked at all the same, and the voice is not. */
    @Test
    fun leftBeforeItsFirstBarsTheTrackLookedAtGetsNothing() {
        val m = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, SongCuts("song"), mode = AutoCut.Selection, shelf = shelf, title = "Ma chanson")
        m.switchStem(1)
        m.ensureSpan()
        sendRefused(m)
        assertEquals("nothing on the bass", 0, count(1))
        // Back: the voice gets its own bars, not the bass's; sent, they are in the workshop at once.
        m.switchStem(VOCALS_STEM)
        m.ensureSpan()
        sendRefused(m)
        assertEquals("sent from the voice", 1, count(VOCALS_STEM))
        assertEquals("still nothing on the bass", 0, count(1))
    }

    /** The bass's bars, moved by hand, are its own piece: no longer only looked at. */
    @Test
    fun barsMovedOnTheTrackLookedAtMakeItItsOwn() {
        val m = model()
        m.switchStem(1)
        m.cursor = 6 * bar
        m.setEnd()
        sendRefused(m)
        sendRefused(m)
        assertEquals("the bass's piece, once", 1, count(1))
    }
}
