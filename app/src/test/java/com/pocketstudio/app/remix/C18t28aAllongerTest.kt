package com.pocketstudio.app.remix

import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.withSongLengthenedForRemix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-28A, C18-remix-203: « Allonger le morceau » when the last part's brick has a passage of the song in its cell. */
class C18t28aAllongerTest {
    /** Two parts of 4 bars (A, then B), a song of 60 s from the second bar at the project's tempo. */
    private fun twoParts(): Project = Project(
        tempoBpm = 120.0, scenes = listOf(Scene("A"), Scene("B")), scene = 0,
        song = listOf(SongPart(0, bars = 4), SongPart(1, bars = 4)),
        remix = Remix(setId = "s", name = "Ma chanson", songBpm = 120.0, seconds = 60.0, atStep = 16, placed = true),
    )

    private fun withPassage(p: Project) = p.copy(remix = p.remix.withCell(1, RemixCell(1, "voix.wav", "Voix", bars = 2, bpm = 120.0, stem = 3)))

    @Test
    fun theMorceauMadeLongerPlaysTheEndOfTheSong() {
        val p = withPassage(twoParts())
        val longer = p.withSongLengthenedForRemix()
        assertTrue("no part added", longer.song.size > p.song.size)
        val added = longer.song.drop(p.song.size).map { longer.remixCellOf(it.sceneFor(SongPart.REMIX)) }
        assertEquals("the added parts loop the passage", added.map { -1 }, added)
    }

    @Test
    fun control_theMorceauMadeLongerWithoutAPassagePlaysTheEndOfTheSong() {
        val longer = twoParts().withSongLengthenedForRemix()
        assertTrue(longer.song.size > 2)
        assertTrue(longer.song.all { longer.remixCellOf(it.sceneFor(SongPart.REMIX)) == -1 })
    }

    /** Every brick has its own passage: a brick without one is found (or made), and the rest of the part stays as it was. */
    @Test
    fun theEndOfTheSongPlaysThoughEveryBrickHasItsPassage() {
        val base = withPassage(twoParts())
        val p = base.copy(remix = base.remix.withCell(0, RemixCell(0, "voix.wav", "Voix", bars = 2, bpm = 120.0, stem = 3)))
        val longer = p.withSongLengthenedForRemix()
        val added = longer.song.drop(p.song.size)
        assertTrue("no part added", added.isNotEmpty())
        assertEquals("the added parts loop a passage", added.map { -1 }, added.map { longer.remixCellOf(it.sceneFor(SongPart.REMIX)) })
        assertEquals("the beat goes on with the same brick", added.map { 1 }, added.map { it.scene })
        assertEquals("the parts already there are untouched", p.song, longer.song.take(p.song.size))
        assertEquals("nothing is lost when it is saved", longer.song, longer.sanitized().song)
    }
}
