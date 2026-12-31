package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lot REP-RESTES-NOTES, the notes' edits: one test (or more) per sentence of its sheet. */
class RepRestesNotesModelTest {
    private val t = NoteClip.TICKS_PER_STEP

    /** S-61-5: « « Humaniser » décale un accord d'un bloc : ses notes restent ensemble. » Only one of its notes chosen. */
    @Test
    fun humanizeKeepsAChordTogetherWhenOneOfItsNotesIsChosen() {
        val chord = listOf(60, 64, 67).map { Note(8 * t, 4 * t, it, velocity = 0.7f) }
        val clip = NoteClip(16, chord + Note(0, t, 72, velocity = 0.7f))
        for (seed in 1..20) {
            val r = NoteEdits.humanize(clip, setOf(chord[1]), Random(seed))
            val now = r.clip.notes.filter { it.pitch in 60..67 }
            assertEquals("one start, seed $seed: $now", 1, now.map { it.start }.distinct().size)
            assertEquals("the chosen note stays the only one chosen", listOf(64), r.selection.map { it.pitch })
            assertTrue("the others keep their strength", now.filter { it.pitch != 64 }.all { it.velocity == 0.7f })
            assertEquals("a note elsewhere does not move", 0, r.clip.notes.single { it.pitch == 72 }.start)
        }
    }

    /** S-18-1: « Je copie des notes qui se fondent dans d'autres déjà là : l'appli ne me dit pas « Plus de place ». » */
    @Test
    fun aCopyMergedIntoLongerAndStrongerNotesIsNotSaidLost() {
        val from = Note(0, 2 * t, 60, velocity = 0.5f)
        val clip = NoteClip(32, listOf(from, Note(16 * t, 8 * t, 60, velocity = 1f)))
        val board = NoteEdits.toClipboard(setOf(from), 16 * t)!!
        assertEquals(0, NoteEdits.pasteOnBar(clip, board, 1, 16 * t).dropped)
        assertEquals(0, NoteEdits.duplicate(clip, setOf(from), 16 * t, wholeBar = true).dropped)
    }

    /** S-18-1, the clip full to its last note: a copy that merges needs no room. */
    @Test
    fun aCopyMergedInAFullClipIsNotSaidLost() {
        var clip = NoteClip(NoteClip.MAX_STEPS)
        val all = (0 until NoteClip.MAX_STEPS).flatMap { s -> (0 until 100).map { Note(s * t, t, 10 + it) } }
        clip = clip.copy(notes = all).sanitized()
        assertEquals("witness: no room", 0, clip.room)
        val from = clip.notes.first()
        val there = clip.notes.first { it.pitch == from.pitch && it.start > from.start }
        assertEquals(0, NoteEdits.paste(clip, listOf(from.copy(start = 0)), there.start).dropped)
    }
}
