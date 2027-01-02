package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.tuto.TutoRollHint
import com.pocketstudio.model.tuto.TutoRollView
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 10, U27 (« La note mise en avant est bien celle que je dois toucher, pas sa voisine. »): replay of the lit
 * dotted note's choice, every dotted note in sight. The lit one is the first to touch: the chord's bottom note when
 * « Accords » writes the chord from it, the earliest note otherwise, never the semitone or the step beside it.
 */
class Tour10EditionLitTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val view = TutoRollView(left = 0f, right = 16 * 40f, top = 0f, bottom = 40 * 20f, stepPx = 40f, rowPx = 20f, high = 84)

    private fun litOf(left: List<Note>, chords: Boolean) = TutoRollHint.lit(aimedNotes(left, chords), view, 16, touched = true, 0f, 0f)

    @Test
    fun aChordsBottomNoteIsLitWhenAChordIsWrittenFromIt() {
        val first = listOf(60, 64, 67).map { Note(0, 4 * t, it) }
        val second = listOf(62, 65, 69).map { Note(4 * t, 4 * t, it) }
        assertEquals(Note(0, 4 * t, 60), litOf(first + second, chords = true))
    }

    @Test
    fun theFirstNoteIsLitNotItsNeighbour() {
        val melody = listOf(Note(0, t, 60), Note(t, t, 61), Note(2 * t, t, 59))
        assertEquals(Note(0, t, 60), litOf(melody, chords = false))
    }
}
