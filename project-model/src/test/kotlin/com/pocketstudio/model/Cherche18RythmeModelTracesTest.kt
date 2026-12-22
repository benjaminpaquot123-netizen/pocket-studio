package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: bars that are not 4/4, and what a deleted track leaves behind. Red on the frozen code. */
class Cherche18RythmeModelTracesTest {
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

    private fun waltz(vararg steps: Int): DrumPattern {
        val drums = steps.fold(DrumPattern()) { d, s -> d.toggle(0, s) }
        return Project(drums = drums).sanitized().withBeatsPerBar(3).drums
    }

    /** Control: a bar with nothing past its end repeats. */
    @Test
    fun aWaltzMadeTwoBarsRepeats() {
        assertEquals(setOf(0, 4, 8, 12, 16, 20), waltz(0, 4, 8).withSteps(24).lanes[0].hits.keys)
    }

    /** The old fourth beat, unheard in 3/4, does not stand for a second bar. */
    @Test
    fun aFourFourBeatTriedInThreeFourThenMadeTwoBarsRepeats() {
        assertEquals(setOf(0, 4, 8, 12, 16, 20), waltz(0, 4, 8, 12).withSteps(24).lanes[0].hits.keys)
    }

    /** A knob learned on a deleted track's volume does not move the next track added. */
    @Test
    fun aKnobLearnedOnADeletedTrackDoesNotMoveTheNextOne() {
        val one = Project().addTrack("Lead")!!
        val id = one.tracks.single().id
        val ch = InstrumentTrack.mixerChannel(id)
        val learned = one.copy(midiMap = listOf(MidiMapping(20, AutoTarget(AutoTarget.VOLUME, ch)), MidiMapping(21, AutoTarget(AutoTarget.VOLUME, 0))))
        val next = learned.removeTrack(id).addTrack("Nappe")!!
        assertEquals("the new track took the same strip", ch, InstrumentTrack.mixerChannel(next.tracks.single().id))
        assertNotNull("another knob stays", next.midiMap.firstOrNull { it.controller == 21 })
        assertEquals(null, next.midiMap.firstOrNull { it.controller == 20 })
    }

    /** « Tout à zéro » puts a track added by hand at 0 dB, not at the level of the assistant's deleted one. */
    @Test
    fun aNewTrackDoesNotTakeTheDeletedOnesStartVolume() {
        val one = Project().addTrack("Lead")!!
        val id = one.tracks.single().id
        val ch = InstrumentTrack.mixerChannel(id)
        val quiet = one.copy(mixer = one.mixer.copy(channels = one.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = 0.2f) else c }))
        val made = quiet.copy(mixer = quiet.mixer.withStartVolumes())
        assertEquals("the assistant's level comes back", 0.2f, made.mixer.atStartVolumes().channels[ch].volume, 0f)
        val next = made.removeTrack(id).addTrack("Nappe")!!
        assertEquals(Channel().volume, next.mixer.atStartVolumes().channels[ch].volume, 0f)
    }

    /** « + Partie neuve » never takes a part a track of the song already plays elsewhere. */
    @Test
    fun aNewPartIsNotOneATrackPlaysElsewhereInTheSong() {
        val a = Scene("A", drums = DrumPattern().toggle(0, 0))
        val p = Project(drums = a.drums, scenes = listOf(a, Scene("B"), Scene("C")), scene = 0, song = listOf(SongPart(0, play = mapOf(SongPart.DRUMS to 1)))).sanitized()
        assertEquals("the song still plays B's drums", 1, p.song[0].play[SongPart.DRUMS])
        assertTrue("B is taken", p.firstEmptyScene() != 1)
    }
}
