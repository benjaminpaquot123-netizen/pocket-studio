package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18-rythme: the pads that play the bass (808, rumble) in a MIDI file, under another kit, in an ending. Red on purpose; `control_` tests are green. */
class Cherche18RythmeModelPads808Test {
    private fun line(vararg hits: Pair<Int, Int>) = hits.associate { (step, pitch) -> step to Hit(0.8f, pitch = pitch) }
    private fun drums(vararg lanes: Pair<Int, Map<Int, Hit>>): DrumPattern {
        val by = lanes.toMap()
        return DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(hits = by[i] ?: emptyMap()) }) }
    }

    @Test
    fun the808LineOfAPadKeepsItsNotesInTheMidiFile() {
        val p = Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = drums(1 to line(0 to 0, 4 to 3, 8 to -2))).sanitized()
        val keys = MidiFile.read(MidiFile.export(p, song = false)).notes.sortedBy { it.start }.map { it.pitch }
        assertEquals("three hits", 3, keys.size)
        assertEquals("steps from the first note", listOf(0, 3, -2), keys.map { it - keys[0] })
    }

    @Test
    fun control_aTrackKeepsItsNotesInTheMidiFile() {
        val notes = listOf(0 to 40, 96 to 43, 192 to 38).map { (at, pitch) -> Note(at, 24, pitch) }
        val keys = MidiFile.read(MidiFile.export(Project(synthNotes = NoteClip(16, notes)).sanitized(), song = false)).notes.sortedBy { it.start }.map { it.pitch }
        assertEquals(listOf(40, 43, 38), keys)
    }

    /** « Trap (808) » on a song with a rumble: nothing else plays the rumble's sixteenths. */
    @Test
    fun the808KitDoesNotPlayTheRumblesHitsOnASnare() {
        val p = Project(padVoices = mapOf(3 to PadVoice(PadVoice.RUMBLE)), drums = drums(0 to line(0 to 0), 3 to line(2 to 0, 3 to 0, 6 to 0))).sanitized()
        val q = StudioDrums.with808Kit(p, "trap")!!
        val hits = q.drums.lanes[3].hits.size
        assertTrue("pad 4: voice ${q.padVoices[3]?.kind}, $hits hits", q.padVoices[3]?.kind == PadVoice.RUMBLE || hits == 0)
    }

    private fun ended(p: Project): Project = p.sanitized().copy(song = listOf(SongPart(0, 4))).sanitized().withEnding()
    private fun Project.soundsAtTheEnd(): Int = partView(song.last()).let { v -> v.drums.lanes.sumOf { it.hits.size } + v.instrumentTracks.sumOf { it.notes.notes.size } }

    @Test
    fun anEndingOfAKickAnd808PartIsNotSilent() {
        val p = ended(Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = drums(0 to line(0 to 0, 8 to 0), 1 to line(0 to 0, 6 to 3))))
        assertEquals("the ending is there", 2, p.song.size)
        assertTrue("hits and notes of the ending: ${p.soundsAtTheEnd()}", p.soundsAtTheEnd() > 0)
    }

    @Test
    fun control_anEndingOfAKickAndBassTrackKeepsTheBass() {
        val base = Project().sanitized().addTrack("Basse")!!
        val p = ended(base.copy(drums = drums(0 to line(0 to 0, 8 to 0))).withTrack(base.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36))))))
        assertEquals(2, p.song.size)
        assertTrue(p.soundsAtTheEnd() > 0)
    }
}
