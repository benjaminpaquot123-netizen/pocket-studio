package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-91-2: « Une mélodie retouchée dans un autre logiciel revient avec toutes ses notes, à leur place. » */
class P38RetouchedTest {
    /** The app's file of a swung melody (half a sixteenth), its notes changed in another program that keeps the app's own events. */
    private fun retouched(change: (List<MidiNote>) -> List<MidiNote>): List<Note> {
        val file = P38Midi.file(Project(swing = 0.5, synthNotes = NoteClip(16, listOf(Note(0, 24, 60), Note(24, 24, 62), Note(96, 24, 64)))))
        return MidiFile.importInto(Project(), file.copy(notes = change(file.notes))).synthNotes.notes.sortedWith(compareBy({ it.start }, { it.pitch }))
    }

    /** Two notes put before the swung sixteenth: both came back on its start, one lost. */
    @Test
    fun twoNotesBeforeTheSwungSixteenthAreBothBack() {
        val back = retouched { it + P38Midi.note(24 + 4, 67, 4) + P38Midi.note(24 + 8, 67, 4) }
        assertEquals(listOf(28, 32), back.filter { it.pitch == 67 }.map { it.start })
    }

    @Test
    fun aNoteMovedOffTheSwingKeepsItsPlace() {
        val back = retouched { notes -> notes.map { if (it.pitch == 62) it.copy(start = 30) else it } }
        assertEquals(listOf(30), back.filter { it.pitch == 62 }.map { it.start })
    }

    /** One before the swung place and one on it, of the same key: never on each other, never swapped. */
    @Test
    fun aNoteBesideTheSwungOneIsKept() {
        val back = retouched { it + P38Midi.note(24, 62, 6) }.filter { it.pitch == 62 }
        assertEquals(2, back.map { it.start }.distinct().size)
        assertEquals(24, back.first().start)
    }

    /** Green control: what was not touched is back on the grid. */
    @Test
    fun control_theUntouchedNotesAreOnTheGrid() = assertEquals(listOf(0, 24, 96), retouched { it }.map { it.start })
}
