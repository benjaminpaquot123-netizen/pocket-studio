package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** REV-98: a one-bar loop stays one bar when the time signature changes (notes and 303 too, not only the drums). */
class BeatsPerBarLoopsTest {
    private val note = Note(start = 0, length = NoteClip.TICKS_PER_STEP, pitch = 60)

    @Test
    fun aOneBarLoopIn34StaysOneBar() {
        val p = Project(synthNotes = NoteClip(steps = 16, notes = listOf(note))).sanitized().withBeatsPerBar(3)
        assertEquals(12, p.drums.steps)
        assertEquals(12, p.synthNotes.steps)
        assertEquals(12, p.acid.length)
        assertEquals(12, p.currentSceneContent().stepsFor(p.stepsPerBar))
    }

    @Test
    fun goingBackTo44GivesTheNotesBack() {
        val late = Note(start = 14 * NoteClip.TICKS_PER_STEP, length = NoteClip.TICKS_PER_STEP, pitch = 64)
        val p = Project(synthNotes = NoteClip(steps = 16, notes = listOf(note, late))).sanitized()
        val back = p.withBeatsPerBar(3).withBeatsPerBar(4)
        assertEquals(16, back.synthNotes.steps)
        assertEquals(listOf(note, late), back.synthNotes.notes)
    }
}
