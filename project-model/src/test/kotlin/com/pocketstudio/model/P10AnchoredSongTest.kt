package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot P-10, S-n3-1: « Ma chanson est posée sur le Drop, je retire ce qui précède puis j'ajoute une partie devant : elle
 * reste sur le Drop. » The controls are named « control ».
 */
class P10AnchoredSongTest {
    private fun song(at: Int) = Project(
        scenes = listOf(Scene("A", label = "Intro"), Scene("B", label = "Drop")),
        song = listOf(SongPart(0, repeats = 8), SongPart(1, repeats = 8)),
    ).sanitized().let { it.copy(remix = it.remix.copy(setId = "song", atStep = at, placed = true)) }

    @Test
    fun theSongStaysOnTheDropWhenItsIntroGoesAndAnotherComes() {
        val p = song(128)
        assertEquals("the song is on the Drop", p.songStepOf(1), p.remix.atStep)
        val alone = p.removeSongPart(0)
        assertEquals("the Drop opens the song", 0, alone.remix.atStep)
        val again = alone.insertSongPart(0, 0)
        assertEquals("the Drop is the second part", 1, again.song[1].scene)
        assertEquals("the song is on the Drop still", again.songStepOf(1), again.remix.atStep)
    }

    /** The same once the project was saved and opened between the two gestures. */
    @Test
    fun theSongStaysOnTheDropAfterTheProjectWasClosed() {
        val alone = ProjectJson.decode(ProjectJson.encode(song(128).removeSongPart(0)))
        val again = alone.insertSongPart(0, 0)
        assertEquals(again.songStepOf(1), again.remix.atStep)
    }

    @Test
    fun control_aSongPlacedAtTheStartStaysAtTheStart() {
        assertEquals(0, song(0).insertSongPart(0, 0).remix.atStep)
        assertEquals(0, song(0).removeSongPart(0).insertSongPart(0, 0).remix.atStep)
    }

    /** An older project has no such field: it opens the same, and nothing new is written in it. */
    @Test
    fun control_anOlderProjectOpensWithoutLosingAnything() {
        for (at in listOf(0, 128)) {
            val text = ProjectJson.encode(song(at))
            assertFalse("a project never moved this way has nothing new in its file", "anchored" in text)
            val open = ProjectJson.decode(text)
            assertEquals("the song, its place and its parts", song(at).remix to song(at).song, open.remix to open.song)
            assertEquals(text, ProjectJson.encode(open))
        }
        assertTrue("atStep" in ProjectJson.encode(song(128)))
    }
}
