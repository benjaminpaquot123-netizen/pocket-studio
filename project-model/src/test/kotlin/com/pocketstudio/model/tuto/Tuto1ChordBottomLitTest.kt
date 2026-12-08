package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Lot TUTO-1, TUTOB-47 (tour 9, t9-15 a#73: « touche la note du bas pointillée de chaque accord », the yellow frame
 * on the chord's top note, Sol, its bottom La♭ near the panel's edge): « Quand le tuto me dit de toucher une note,
 * je vois le cadre jaune sur cette note. » The roll's chord mode off, every note of the chord is dotted: the one lit
 * is the chord's bottom note, the one the line asks for.
 */
class Tuto1ChordBottomLitTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val row = 20f
    private val view = TutoRollView(left = 0f, right = 16 * 40f, top = 0f, bottom = 30 * row, stepPx = 40f, rowPx = row, high = 84)

    @Test
    fun theChordsBottomNoteIsTheOneLit() {
        // A♭ major 7 over A♭3: La♭, Do, Mi♭, Sol; then the next chord.
        val first = listOf(56, 60, 63, 67).map { Note(0, 4 * t, it) }
        val second = listOf(58, 61, 65, 68).map { Note(4 * t, 4 * t, it) }
        val left = first + second
        assertEquals("all in sight", true, left.all { TutoRollHint.inRows(it, view) && TutoRollHint.inTime(it, view) })
        assertEquals(Note(0, 4 * t, 56), TutoRollHint.next(left, view, 16))
        assertEquals(Note(0, 4 * t, 56), TutoRollHint.lit(left, view, 16, touched = false))
        assertEquals(Note(0, 4 * t, 56), TutoRollHint.lit(left, view, 16, touched = true))
    }

    @Test
    fun onceTheBottomIsLaidTheNextChordsBottomIsLit() {
        val second = listOf(58, 61, 65, 68).map { Note(4 * t, 4 * t, it) }
        assertEquals(Note(4 * t, 4 * t, 58), TutoRollHint.lit(second, view, 16, touched = true))
    }
}
