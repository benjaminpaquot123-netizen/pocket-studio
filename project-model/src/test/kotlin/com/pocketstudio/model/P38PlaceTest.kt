package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-79-3: « J'exporte puis réimporte une seule partie : elle revient à la même place. » */
class P38PlaceTest {
    @Test
    fun aMelodyThatEntersOnTheSecondBarComesBackThere() {
        val back = P38Midi.back(Project(synthNotes = NoteClip(32, listOf(Note(16 * 24, 24, 60), Note(20 * 24, 24, 62)))))
        assertEquals(listOf(384, 480), P38Midi.run { back.synthNotes.places() })
        assertEquals("the loop", 32, back.synthNotes.steps)
    }

    @Test
    fun drumsThatEnterOnTheSecondBarComeBackThere() {
        val back = P38Midi.back(Project(drums = P38Midi.beat(0 to P38Midi.line(16, 24), steps = 32)))
        assertEquals(listOf(16, 24), P38Midi.run { back.on(0) })
        assertEquals("the pattern", 32, back.drums.steps)
    }

    @Test
    fun aPartThatStopsBeforeTheEndKeepsItsLoop() {
        assertEquals(32, P38Midi.back(Project(drums = P38Midi.beat(0 to P38Midi.line(0, 8), steps = 32))).drums.steps)
        assertEquals(64, P38Midi.back(Project(synthNotes = NoteClip(64, listOf(Note(0, 24, 60))))).synthNotes.steps)
    }

    /** A note added past its end in another program: the loop grows, nothing moves. */
    @Test
    fun aPartMadeLongerElsewhereKeepsItsPlace() {
        val file = P38Midi.file(Project(synthNotes = NoteClip(32, listOf(Note(16 * 24, 24, 60)))))
        val back = MidiFile.importInto(Project(), file.copy(notes = file.notes + P38Midi.note(40 * 24)))
        assertEquals(listOf(384, 960), P38Midi.run { back.synthNotes.places() })
        assertEquals(64, back.synthNotes.steps)
    }

    /** Green control: another program's part still starts on its own first bar. */
    @Test
    fun control_anotherProgramsPartStartsOnItsBar() =
        assertEquals(listOf(0, 96), P38Midi.run { foreign(note(384), note(480)).project.synthNotes.places() })

    /** Past sixteen bars, the longest loop, the song is cut at its end, not at its start. */
    @Test
    fun aPartOfALongSongComesBackOnItsBar() {
        fun long(vararg notes: MidiNote) = MidiFile.importInto(Project(), MidiFile.Content(notes.toList(), 120.0, 0, 20 * 16))
        assertEquals(listOf(384, 768), P38Midi.run { long(note(384), note(768)).synthNotes.places() })
        assertEquals(listOf(16), P38Midi.run { long(hit(384)).on(0) })
    }
}
