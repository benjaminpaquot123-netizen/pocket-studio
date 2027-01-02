package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-59: chords in 3/4, in the scenes a take mixes in, and a slow strum on a short chord. */
class C18t59SceneChordsTest {
    private val cMajor = Harmony()

    /** A one-bar melody under two chords, the part two bars long. */
    private fun followed(beats: Int): NoteClip {
        val bar = beats * 4
        val clip = NoteClip(steps = bar, notes = listOf(Note(0, 96, 60)))
        val p = Project(beatsPerBar = beats, harmony = cMajor, drums = DrumPattern(steps = bar * 2), synthNotes = clip).sanitized()
        return ChordTrack.reharmonized(p, clip, bar * 2, listOf(0, 0), listOf(0, 4))
    }

    /** Control: in 4/4 the one-bar loop is written out over the two chords. */
    @Test
    fun aOneBarMelodyFollowsTheChordsInFourFour() {
        val out = followed(4)
        assertEquals(32, out.steps)
        assertEquals(2, out.notes.size)
        assertTrue("the second bar moved to its chord", out.notes[0].pitch % 12 != out.notes[1].pitch % 12)
    }

    /** « Accords du morceau » in 3/4: the same loop follows the chords too. */
    @Test
    fun aOneBarMelodyFollowsTheChordsInThreeFour() {
        val out = followed(3)
        assertEquals("written out over the two bars", 24, out.steps)
        assertEquals(2, out.notes.size)
    }

    private fun chordsMoved(song: List<SongPart>): Boolean {
        val chord = NoteClip(notes = listOf(60, 64, 67).map { Note(0, 96, it) })
        var p = Project(harmony = Harmony(root = 0, scale = Scale.Major)).sanitized().addTrack("Nappe")!!
        p = p.withTrack(p.track(1).copy(notes = chord, followChords = true)).sanitized().copySceneTo(1)
        val before = p.copy(song = song).sanitized()
        val after = ChordTrack.withProgression(before, Progression.Sad)
        assertNotEquals("the part's own scene moves", before.allScenes[0].trackNotes[1], after.allScenes[0].trackNotes[1])
        return before.allScenes[1].trackNotes[1] != after.allScenes[1].trackNotes[1]
    }

    @Test
    fun control_theChordsMoveTheScenesOfEveryPart() = assertTrue(chordsMoved(listOf(SongPart(0), SongPart(1))))

    @Test
    fun theChordsMoveASceneHeardThroughATake() =
        assertTrue("the track heard in the song keeps its old chords", chordsMoved(listOf(SongPart(0, play = mapOf(SongPart.inst(1) to 1)))))

    /** A chord of one sixteenth with a slow strum: all its notes are heard. */
    @Test
    fun aSlowStrumPlaysEveryNoteOfAShortChord() {
        val clip = NoteClip(notes = listOf(60, 64, 67).map { Note(0, 24, it) })
        val played = Performance(strum = 16).expand(clip)
        assertEquals(setOf(60, 64, 67), played.map { it.pitch }.toSet())
    }
}
