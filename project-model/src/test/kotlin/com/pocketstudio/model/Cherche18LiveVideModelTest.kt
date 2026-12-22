package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone live: bricks emptied, and which brick is free for a copy. */
class Cherche18LiveVideModelTest {
    private fun played() = Project().sanitized().let { it.copy(drums = it.drums.toggle(0, 0)) }.sanitized()

    /** « Vider » on a brick whose chords were chosen: the brick is empty. */
    @Test
    fun emptyingABrickWithChordsEmptiesIt() {
        val p = ChordTrack.withChords(played(), 0, listOf(0, 3, 4, 0))
        assertTrue("chords written", p.allScenes[0].chords.isNotEmpty())
        assertTrue("empty", p.clearCurrentScene().allScenes[0].isEmpty)
    }

    /** Witness: without chords it is. */
    @Test
    fun emptyingABrickWithoutChordsEmptiesIt() = assertTrue(played().clearCurrentScene().allScenes[0].isEmpty)

    /** Bricks A and C with drums, B empty between them; the song plays A. */
    private fun emptyBetween() = played().switchScene(2).let { it.copy(drums = it.drums.toggle(1, 4)) }.sanitized().switchScene(0).insertSongPart(0, 0)

    /** One track of the song's part plays the empty brick B (it rests there): a copy does not land in B. */
    @Test
    fun aBrickOneTrackOfTheSongPlaysIsNotFree() {
        val p = emptyBetween().withPartScene(0, SongPart.DRUMS, 1)
        assertTrue("B is empty", p.allScenes[1].isEmpty)
        assertEquals("the drums rest in B", mapOf(SongPart.DRUMS to 1), p.song[0].play)
        assertEquals("the first free brick", 3, p.firstEmptyScene())
    }

    /** Witness: B is free when nothing plays it. */
    @Test
    fun aBrickNothingPlaysIsFree() = assertEquals(1, emptyBetween().firstEmptyScene())
}
