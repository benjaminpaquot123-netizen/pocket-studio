package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Lot C18T-28B, C18-remix-125: after « Couper », the lines of the song's tracks in the Structure go as far as the song is
 * heard, also when its tempo is too far from the project's to be fitted.
 */
class C18t28bStemLinesTest {
    /** A song of 180 s at 90 BPM on a project of 60 bars at [bpm], cut at the project's end. */
    private fun cut(bpm: Double) = Project(
        tempoBpm = bpm,
        song = listOf(SongPart(0, bars = 60)),
        remix = Remix(setId = "s", name = "Song", songBpm = 90.0, seconds = 180.0, followTempo = true, placed = true),
    ).withRemixCutAtSongEnd()

    /** 60 bars at 200 BPM last 72 s, the song is heard all along: its lines stopped at 45 %. */
    @Test
    fun theLinesOfASongTooFarGoToTheEnd() {
        val p = cut(200.0)
        repeat(4) { stem -> assertEquals("end of the line of stem $stem", 1f, p.remixStemSpans(stem).single().last().endInclusive, 1e-3f) }
        assertEquals("song seconds heard at the end", 72.0, p.remixTimeAtStep(960), 1e-6)
    }

    /** Control: at 120 BPM the song is fitted and its lines go to the end too. */
    @Test
    fun controlTheLinesOfAFittedSongGoToTheEnd() {
        val p = cut(120.0)
        repeat(4) { stem -> assertEquals(1f, p.remixStemSpans(stem).single().last().endInclusive, 1e-3f) }
        assertEquals("song seconds heard at the end", 120.0 * 120 / 90, p.remixTimeAtStep(960), 1e-6)
    }
}
