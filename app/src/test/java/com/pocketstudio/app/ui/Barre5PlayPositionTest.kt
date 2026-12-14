package com.pocketstudio.app.ui

import com.pocketstudio.app.rhythm.SessionUi
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot BARRE-5 guards (from F26) (both defects already fixed elsewhere, kept from coming back):
 * - DIALOG-41: « Jouer à partir d'ici » while the song plays: the strip says the part waiting (« … : ensuite »)
 *   until the engine reaches it, then names it as the part playing.
 * - SEA-24: the song's counter never goes past its last bar, whatever bar the engine reports.
 */
class Barre5PlayPositionTest {
    private val song = Project(
        scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), label = "Intro"), Scene("B", DrumPattern().toggle(1, 4), label = "Refrain")),
        song = listOf(SongPart(0), SongPart(1)),
    ).sanitized()

    private val intro = partName(song, song.song[0].scene)
    private val refrain = partName(song, song.song[1].scene)

    @Test
    fun playFromHereWhilePlayingSaysThePartWaitingThenThePartPlaying() {
        val waiting = stripPosition(song, playing = true, session = SessionUi(songIndex = 0, queued = 1), bar = 0, playFrom = 0, loopPart = false)
        assertEquals(intro, waiting?.name)
        assertEquals(refrain, waiting?.next)
        val reached = stripPosition(song, playing = true, session = SessionUi(songIndex = 1, queued = -1), bar = -1, playFrom = 0, loopPart = false)
        assertEquals(refrain, reached?.name)
        assertNull(reached?.next)
    }

    @Test
    fun theSongCounterNeverPassesTheLastBar() {
        val bars = playPosition(song, playing = true, songIndex = 0, bar = 0, playFrom = 0, loopPart = false)!!.bars
        for (bar in listOf(-1, bars - 1, bars, bars + 3, 10_000)) {
            val pos = playPosition(song, playing = true, songIndex = song.song.size - 1, bar = bar, playFrom = 0, loopPart = false)
            assertTrue("bar $bar reported: ${pos?.bar} / ${pos?.bars}", pos != null && pos.bar in 1..pos.bars)
            assertEquals(bars, pos!!.bars)
        }
    }

    @Test
    fun aLoopedPartCounterNeverPassesItsLastBar() {
        // Playing with no song part (songIndex -1): the scene loops, whatever loopPart says.
        val pos = playPosition(song, playing = true, songIndex = -1, bar = 999, playFrom = 0, loopPart = false)
        assertTrue("looped part: ${pos?.bar} / ${pos?.bars}", pos != null && pos.loop && pos.bar in 1..pos.bars)
    }
}
