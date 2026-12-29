package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** S-28a-5 and S-28a-6. */
class P35RemixLengthTest {
    private val base = Project(
        song = listOf(SongPart(0, bars = 4), SongPart(1, bars = 4)),
        remix = Remix(setId = "s", name = "Boys", songBpm = 120.0, seconds = 60.0, atStep = 16, placed = true),
    )

    private fun bricks(n: Int) = base.copy(
        scenes = List(n) { Scene(label = "B$it") },
        remix = (0 until n).fold(base.remix) { r, i -> r.withCell(i, RemixCell(i, "voix.wav", "Voix", bars = 2, bpm = 120.0, stem = 3)) },
    )

    /** Every brick holds a passage and none can be added: parts added would play that passage again, not the song. */
    @Test fun withEveryBrickTakenLengtheningDoesNotReplayThePassage() {
        val full = bricks(Scene.MAX)
        assertTrue(full.remixOverrunSeconds() > 0)
        assertEquals(full.song, full.withSongLengthenedForRemix().song)
        // One brick left: the song is still made longer.
        val room = bricks(Scene.MAX - 1)
        assertTrue(room.withSongLengthenedForRemix().song.size > room.song.size)
    }

    /** Song at 120, project at 40: too far, heard at its own speed. Cut at the end, its stems are drawn to that end. */
    @Test fun aSongTooFarFromTheTempoIsDrawnUpToItsCut() {
        val far = base.copy(tempoBpm = 40.0).withRemixCutAtSongEnd()
        assertTrue("cut: ${far.remix.heardEnd()}", far.remix.heardEnd() < 60.0)
        for (stem in 0..3) {
            val last = far.remixStemSpans(stem).last()
            assertEquals("stem $stem: $last", 1f, last.last().endInclusive, 0.01f)
        }
        val near = base.copy(tempoBpm = 110.0).withRemixCutAtSongEnd()
        assertEquals(1f, near.remixStemSpans(0).last().last().endInclusive, 0.01f)
    }
}
