package com.pocketstudio.model

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, rhythm: a humanised arpeggio, and a song put in bricks in a project that does not count four. */
class Cherche18RythmeModelBriquesTest {
    private val chord = NoteClip(
        steps = 16,
        notes = listOf(60, 64, 67).map { Note(start = 96, length = 96, pitch = it) },
        performance = Performance(arp = ArpMode.Up, arpRate = 24),
    )

    /** Control: the arpeggio plays its notes one after the other. */
    @Test
    fun anArpeggioPlaysOneNoteAfterTheOther() {
        assertTrue(NoteEdits.hasChords(chord.notes))
        assertEquals(4, chord.performance.expand(chord).map { it.start }.distinct().size)
    }

    /** « Humaniser » nudges the chord, it does not take it apart: the arpeggio goes on. */
    @Test
    fun aHumanisedChordStillPlaysItsArpeggio() {
        for (seed in 1..20) {
            val human = NoteEdits.humanize(chord, chord.notes.toSet(), Random(seed)).clip
            assertTrue("seed $seed: still a chord", NoteEdits.hasChords(human.notes))
            assertEquals("seed $seed: arpeggio notes", 4, human.performance.expand(human).size)
        }
    }

    private fun bars(n: Int, drums: Float, bass: Float, other: Float, voice: Float) = List(n) { floatArrayOf(drums, bass, other, voice) }

    private val levels = bars(4, 0f, 0f, 0.3f, 0f) + bars(8, 0.6f, 0.6f, 0.4f, 0.8f) + bars(8, 1f, 1f, 1f, 1f) +
        bars(8, 0.6f, 0.6f, 0.4f, 0.8f) + bars(8, 1f, 1f, 1f, 1f) + bars(4, 0f, 0f, 0.3f, 0f)

    private val sections = SongSections.detect(
        List(Remix.STEMS) { k -> FloatArray(levels.size) { levels[it][k] * (0.95f + 0.1f * (it % 3) / 2f) } },
    )

    private fun placed(beats: Int) =
        Project(tempoBpm = 120.0, beatsPerBar = beats, remix = Remix("song", "Song", songBpm = 120.0, seconds = 80.0)).withRemixPlaced()

    /** Steps from the project's start to its third part (the song's first chorus, at its bar 12 of four beats: step 192). */
    private fun chorusAt(p: Project) = p.song.take(2).sumOf { p.partSteps(it) }

    /** Control: in 4/4 the bricks hold the whole song and « Refrain » starts on its chorus. */
    @Test
    fun inFourTheBricksFollowTheSong() {
        val made = placed(4).withSongSections(sections)!!
        assertEquals(640, made.song.sumOf { made.partSteps(it) })
        assertEquals(192, chorusAt(made))
    }

    /** Control: without the bricks, a project in 3/4 gives the song all its length. */
    @Test
    fun inThreeTheSongWithoutBricksIsWhole() {
        val p = placed(3)
        assertTrue(p.song.sumOf { p.partSteps(it) } >= 640)
    }

    @Test
    fun inThreeTheBricksHoldTheWholeSong() {
        val made = placed(3).withSongSections(sections)!!
        assertTrue("steps: ${made.song.sumOf { made.partSteps(it) }}", made.song.sumOf { made.partSteps(it) } >= 640)
    }

    @Test
    fun inThreeTheChorusBrickStartsOnTheChorus() {
        val made = placed(3).withSongSections(sections)!!
        assertTrue("chorus at ${chorusAt(made)}, the song's at 192", kotlin.math.abs(chorusAt(made) - 192) <= made.stepsPerBar)
    }
}
