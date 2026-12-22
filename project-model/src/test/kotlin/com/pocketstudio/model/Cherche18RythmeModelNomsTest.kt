package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a track taken for another because of the word in its name. Red on the frozen code. */
class Cherche18RythmeModelNomsTest {
    /** Drums, a bass, and chords on a track called [chords], all playing over one part. */
    private fun song(chords: String): Project {
        var p = Project().sanitized().addTrack("Basse")!!.addTrack(chords)!!
        p = p.copy(drums = DrumPattern().toggle(0, 0).toggle(0, 8))
            .withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
            .withTrack(p.track(2).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60), Note(0, 96, 64), Note(0, 96, 67)))))
        return p.copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
    }

    /** The parts of the chords and of their copy silenced by « Énergie » [level]. */
    private fun silencedChords(name: String, level: Int): List<String> {
        val p = song(name)
        val before = p.tracks.map { it.id }.toSet()
        val q = p.duplicateTrack(2)!!
        val copy = q.tracks.first { it.id !in before }
        assertEquals("$name 2", copy.name)
        val muted = q.withPartEnergy(0, level).song[0].muted
        return listOf(q.track(2), q.track(copy.id)).filter { SongPart.inst(it.id) in muted }.map { it.name }
    }

    @Test
    fun control_theCopyOfAPadKeepsPlayingWhenTheEnergyIsLow() =
        assertEquals(emptyList<String>(), silencedChords("Nappe", 1) + silencedChords("Nappe", 2))

    @Test
    fun theCopyOfThePianoKeepsPlayingWhenTheEnergyIsLow() = assertEquals(
        emptyList<String>(), listOf("Piano", "Orgue", "Clavier", "Stabs").flatMap { silencedChords(it, 1) + silencedChords(it, 2) },
    )

    /** A high melody on a track called [name]: is it muted by « Énergie » 2, does it play in the « Fin » ? */
    private fun treated(name: String): Pair<Boolean, Boolean> {
        var p = song("Nappe").addTrack(name)!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 24, 72), Note(24, 24, 74), Note(48, 24, 76))))).sanitized()
        val end = p.withEnding()
        assertEquals(3, end.song.size)
        return (SongPart.inst(id) in p.withPartEnergy(0, 2).song[0].muted) to end.song.last().plays(SongPart.inst(id))
    }

    @Test
    fun control_aCelloIsTreatedAsAMelody() = assertEquals(treated("Lead"), treated("Violoncelle"))

    @Test
    fun aBassoonIsTreatedAsAMelody() = assertEquals("muted by the energy 2, plays in the end", treated("Lead"), treated("Basson"))

    /** The assistant's riser of an old project, called « Montée », still ends the song with its one hit. */
    @Test
    fun control_theAssistantsOldRiserStillHitsInTheEnding() {
        var p = song("Nappe").addTrack("Montée")!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60))))).sanitized()
        val end = p.withEnding()
        assertEquals(1, end.allScenes[end.song.last().scene].trackNotes[id]!!.notes.size)
        assertTrue(end.song.last().plays(SongPart.inst(id)))
    }

    /** A melody on a track the user calls [name], then « Fin »; its notes in the end part. */
    private fun melodyInTheEnd(name: String): List<Note> {
        val tune = listOf(Note(0, 24, 72), Note(24, 24, 74), Note(48, 24, 76), Note(72, 24, 79))
        var p = song("Nappe").addTrack(name)!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = tune))).sanitized()
        val end = p.withEnding()
        assertEquals(3, end.song.size)
        return end.allScenes[end.song.last().scene].let { it.trackNotes[id]!!.notes }
    }

    @Test
    fun control_aMelodyIsKeptInTheEnding() = assertEquals(4, melodyInTheEnd("Lead").size)

    @Test
    fun aMelodyCalledMonteeIsKeptInTheEnding() = assertEquals(4, melodyInTheEnd("Montée").size)
}
