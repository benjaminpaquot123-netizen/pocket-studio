package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * C18-remix-125: « Quand la chanson est trop loin de mon tempo pour être calée, sa longueur et la fin du morceau suivent
 * ce que j'entends. » The parts made of a song too fast or slow to be fitted were counted as if it were.
 */
class RepRestesPlancheSectionsTest {
    private val sections = listOf(
        SongSection("Intro", fromBar = 0, bars = 4, group = 0),
        SongSection("Couplet", fromBar = 4, bars = 8, group = 1),
        SongSection("Refrain", fromBar = 12, bars = 8, group = 2),
    )

    /** The bars of the parts made of a 20-bar song at [songBpm] in a project at [projectBpm]. */
    private fun bars(songBpm: Double, projectBpm: Double, follows: Boolean = true): List<Int?> {
        val seconds = 20 * 4 * 60.0 / songBpm
        val p = Project(tempoBpm = projectBpm, remix = Remix("a", "A", songBpm = songBpm, seconds = seconds, followTempo = follows)).withRemixPlaced()
        return p.withSongSections(sections)!!.song.map { it.bars }
    }

    /** 80 BPM in 200: played as it is, a bar of the song lasts two and a half of the project's. */
    @Test
    fun aSongTooFarToBeFittedMakesPartsAsLongAsItIsHeard() {
        assertEquals("as a song that does not follow", bars(80.0, 200.0, follows = false), bars(80.0, 200.0))
        assertEquals(listOf(10, 20, 20), bars(80.0, 200.0))
    }

    @Test
    fun aFittedSongKeepsItsOwnBars() = assertEquals(listOf(4, 8, 8), bars(100.0, 120.0))
}
