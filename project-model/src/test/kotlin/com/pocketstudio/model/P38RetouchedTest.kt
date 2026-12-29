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
        assertEquals(2, back.filter { it.pitch == 67 }.map { it.start }.distinct().size)
        assertNear(listOf(28, 32), back.filter { it.pitch == 67 })
    }

    @Test
    fun aNoteMovedOffTheSwingKeepsItsPlace() {
        val back = retouched { notes -> notes.map { if (it.pitch == 62) it.copy(start = 30) else it } }
        assertNear(listOf(30), back.filter { it.pitch == 62 })
    }

    /** One before the swung place and one on it, of the same key: never on each other, never swapped. */
    @Test
    fun aNoteBesideTheSwungOneIsKept() {
        val back = retouched { it + P38Midi.note(24, 62, 6) }.filter { it.pitch == 62 }
        assertEquals(2, back.map { it.start }.distinct().size)
        assertNear(listOf(24, 36), back)
    }

    /** Green control: what was not touched is back on the grid. */
    @Test
    fun control_theUntouchedNotesAreOnTheGrid() = assertEquals(listOf(0, 24, 96), retouched { it }.map { it.start })

    /** When a note at [start] sounds, in ticks, the odd sixteenths late by [swing] of one: as the engine plays it. */
    private fun heard(start: Int, swing: Double) = (start / 24).let { s -> if (s % 2 == 1) s * 24 + swing * 24 + start % 24 * (1 - swing) else start.toDouble() }

    /** In order and as near as the app can play them: nothing sounds between a sixteenth's straight place and its swung one, so half of that at most. */
    private fun assertNear(due: List<Int>, notes: List<Note>, swing: Double = 0.5) {
        val played = notes.map { heard(it.start, swing) }
        assertEquals("$played", played.sorted(), played)
        assertEquals("$played", due.size, played.size)
        due.zip(played).forEach { (d, h) -> assertEquals("due at $due, heard at $played", d.toDouble(), h, swing * 12 + 0.5) }
    }

    @Test
    fun aNoteAddedBeforeTheSwungOneIsHeardBeforeIt() {
        val back = retouched { it + P38Midi.note(28, 67, 4) }
        assertNear(listOf(28, 36), back.filter { it.start in 1..90 })
    }

    /** The other program dropped the app's own marks: back in its project, the notes are not swung a second time. */
    @Test
    fun aFileWithoutItsMarksIsNotSwungTwice() {
        val files = listOf(
            0.5 to listOf(0, 36, 96),
            0.5 to (0 until 16).map { it * 24 + it % 2 * 12 } + 6,
            0.17 to (0 until 16).map { it * 24 + it % 2 * 4 },
            0.25 to listOf(0, 30, 48, 78, 101),
        )
        for ((swing, ticks) in files) {
            val p = P38Midi.foreign(*ticks.sorted().map { P38Midi.note(it, length = 4) }.toTypedArray(), into = Project(swing = swing)).project
            assertEquals(swing, p.swing, 1e-9)
            ticks.sorted().zip(p.synthNotes.notes.map { it.start }.sorted()).forEach { (due, start) -> assertEquals("swing $swing", due.toDouble(), heard(start, swing), 1.0) }
        }
    }
}
