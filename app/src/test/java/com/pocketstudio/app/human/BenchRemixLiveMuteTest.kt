package com.pocketstudio.app.human

import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 5, T5-Cb-67 (tour 11, lot T11-RESTES2): the song's column muted in the Live silences the engine's channel
 * (proved without the bench: Tour5AppProof4Test#theSongsColumnMutedInTheLiveMutesItsChannel), but the bench's line
 * of what is heard still said « avec la chanson … entière »: [HumanTester.remixHeardLine] read the stems only.
 * Guard: the Live's mute comes first; without it, the line is the same as before.
 */
class BenchRemixLiveMuteTest {
    private val song = Remix(setId = "set1", name = "Chanson test")

    @Test fun theSongsColumnMutedInTheLiveIsSaidSilent() {
        val line = HumanTester.remixHeardLine(song, setOf(SongPart.REMIX), loaded = true, stepsPerBar = 16) { "" }
        assertEquals("la chanson « Chanson test » est coupée dans le Live", line)
    }

    @Test fun anotherColumnMutedLeavesTheSongHeard() {
        val line = HumanTester.remixHeardLine(song, setOf("drums"), loaded = true, stepsPerBar = 16) { "" }
        assertEquals("avec la chanson « Chanson test » entière", line)
    }

    @Test fun noSongNoLine() {
        assertEquals(null, HumanTester.remixHeardLine(Remix(), setOf(SongPart.REMIX), loaded = true, stepsPerBar = 16) { "" })
        val parts = HumanTester.remixHeardLine(song.copy(stems = song.stems.mapIndexed { i, m -> m.copy(mute = i != 0) }), emptySet(), true, 16) { "" }
        assertTrue(parts, parts!!.startsWith("avec la batterie seule de"))
    }
}
