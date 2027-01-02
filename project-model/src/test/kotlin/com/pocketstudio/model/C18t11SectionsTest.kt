package com.pocketstudio.model

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-11 (C18-remix-97, 113, 114): a song's parts made bricks, in any time signature, to the song's last note. */
class C18t11SectionsTest {
    private val sections = listOf(SongSection("Intro", 0, 8, 0), SongSection("Refrain", 8, 32, 1), SongSection("Fin", 40, 8, 2))

    private fun project(beats: Int = 4, seconds: Double = 96.0, songBpm: Double = 120.0, tempo: Double = 120.0, follow: Boolean = false) =
        Project(tempoBpm = tempo, beatsPerBar = beats, remix = Remix("s", "S", songBpm = songBpm, seconds = seconds, followTempo = follow))

    private fun Project.songSteps() = song.sumOf { partSteps(it) }

    @Test
    fun inEveryTimeSignatureEachPartStartsOnItsNearestBarAndTheSongIsWhole() {
        for (beats in 2..7) {
            val p = project(beats).withRemixPlaced().withSongSections(sections)!!
            val starts = p.song.indices.filter { it == 0 || p.song[it].scene != p.song[it - 1].scene }.map { p.songStepOf(it) }
            listOf(0, 128, 640).zip(starts).forEach { (want, got) -> assertTrue("$beats beats: $got for $want", abs(got - want) * 2 <= p.stepsPerBar) }
            assertEquals("$beats beats", 3, starts.size)
            assertEquals("$beats beats", 0L, p.remixOverrunSteps())
            assertTrue("$beats beats: no empty bar at the end", p.songSteps() - p.remixSteps() < p.stepsPerBar)
        }
    }

    /** The song played as it is in a project at another tempo: its parts fall where they are heard. */
    @Test
    fun aSongNotFollowingTheTempoHasItsPartsWhereTheyAreHeard() {
        val p = project(songBpm = 100.0, seconds = 115.2, tempo = 150.0).withRemixPlaced().withSongSections(sections)!!
        assertEquals(listOf(12, 48, 12), p.song.map { it.bars })
        assertEquals(0L, p.remixOverrunSteps())
    }

    @Test
    fun control_aSongFollowingTheTempoKeepsItsOwnBars() {
        val p = project(songBpm = 100.0, seconds = 115.2, tempo = 150.0, follow = true).withRemixPlaced().withSongSections(sections)!!
        assertEquals(listOf(8, 32, 8), p.song.map { it.bars })
        assertEquals(0L, p.remixOverrunSteps())
    }

    /** The end of the song the parts left out (less than half a bar) is in the last part. */
    @Test
    fun theLastPartLastsAsLongAsTheSong() {
        val p = project(seconds = 96.6).withRemixPlaced().withSongSections(sections)!!
        assertEquals(listOf(8, 32, 9), p.song.map { it.bars })
    }

    /** Longer than one part can be (256 bars): the brick plays on in a second part, nothing cut. */
    @Test
    fun aPartTooLongForOneGoesOnInTheNext() {
        val p = project(beats = 2, seconds = 400.0).withRemixPlaced().withSongSections(listOf(SongSection("Intro", 0, 8), SongSection("Refrain", 8, 192)))!!
        assertEquals(listOf(16, 256, 128), p.song.map { it.bars })
        assertEquals(p.song[1].scene, p.song[2].scene)
        assertEquals(0L, p.remixOverrunSteps())
    }

    private fun withBeatIn(scene: Int) = project().switchScene(scene).let { it.copy(drums = it.drums.toggle(0, 0)) }.switchScene(0).sanitized()

    @Test
    fun theBricksAreProposedOnlyWhenBriqueAIsEmpty() {
        assertTrue(SongImport.defaults(project()).bricks)
        assertEquals(false, SongImport.defaults(withBeatIn(0)).bricks)
        assertTrue(SongImport.defaults(withBeatIn(1)).bricks)
    }

    /** A beat in another brick than A: the bricks take it along, the one it came from is left alone. */
    @Test
    fun theBeatOfAnotherBrickPlaysInTheBricksMade() {
        val before = withBeatIn(1)
        val p = before.withRemixPlaced().withSongSections(sections)!!
        assertEquals(listOf("Intro", "Refrain", "Fin"), p.song.map { p.sceneLabel(it.scene) })
        assertTrue(p.song.all { p.allScenes[it.scene].drums.lanes[0].hits.size == 1 })
        assertEquals("", p.sceneLabel(1))
        assertEquals(before.scene, p.scene)
        assertEquals(p.allScenes[0].drums, p.drums)
    }

    @Test
    fun control_anEmptyProjectGetsEmptyBricks() =
        assertTrue(project().withRemixPlaced().withSongSections(sections)!!.allScenes.all { it.isEmpty })
}
