package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Lot C18T-28A, C18-remix-125: « Couper la chanson à la fin » on a song too far from the project's tempo to be
 * fitted. It plays at its own speed: the cut falls where the project's song ends for the ear.
 */
class C18t28aCouperTest {
    /** A song of 180 s at 90 BPM coming in on step 0 of a project of [bars] bars at [bpm]. */
    private fun project(bpm: Double, bars: Int) = Project(
        tempoBpm = bpm,
        song = listOf(SongPart(0, bars = bars)),
        remix = Remix(setId = "s", name = "Song", songBpm = 90.0, seconds = 180.0, followTempo = true, placed = true),
    )

    /** 50 bars at 200 BPM last 60 s: 60 s of the song are heard, not the 133 s a fitted one would play. */
    @Test
    fun theCutFallsWhereTheProjectEnds() {
        val cut = project(200.0, 50).withRemixCutAtSongEnd()
        cut.remix.stems.forEach { assertEquals("seconds of the song kept", 60.0, it.clips!!.single().end, 1e-6) }
        assertEquals("nothing is said to run over any more", 0, cut.remixOverrunSeconds())
    }

    /** 100 bars last 120 s: the song runs over, so the cut is there to offer. */
    @Test
    fun aSongThatRunsOverCanAlwaysBeCut() {
        val p = project(200.0, 100)
        assertEquals(60, p.remixOverrunSeconds())
        assertNotEquals("the cut changes nothing", p, p.withRemixCutAtSongEnd())
        assertEquals(0, p.withRemixCutAtSongEnd().remixOverrunSeconds())
    }

    /** Control: at 120 BPM the song is fitted: 30 bars last 60 s and play 80 s of it. */
    @Test
    fun controlAFittedSongIsCutAtItsFittedPlace() {
        val cut = project(120.0, 30).withRemixCutAtSongEnd()
        cut.remix.stems.forEach { assertEquals("seconds of the song kept", 80.0, it.clips!!.single().end, 1e-6) }
        assertEquals(0, cut.remixOverrunSeconds())
    }
}
