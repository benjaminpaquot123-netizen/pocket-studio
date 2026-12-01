package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 11, N22: « Quand je pose un accord dans le piano roll, je l'entends. » A touch on the tutorial's dotted chord
 * (« Accords » on) wrote its three notes through a whole-clip edit, which plays nothing: the chord landed silent,
 * while a chord written off the tutorial sounds. The dotted chord is now heard as it is written.
 */
class Tour11SDottedChordHeardTest {
    private val chord = listOf(Note(0, 4, 60), Note(0, 4, 64), Note(0, 4, 67))

    @Test
    fun aDottedChordIsHeardWhenWritten() {
        val heard = mutableListOf<List<Int>>()
        var written: NoteClip? = null
        writeDotted(chord, NoteClip(16, emptyList()), PianoRollActions(replaceClip = { c, _ -> written = c }), hear = { heard += it })
        assertEquals(3, written?.notes?.size)
        assertEquals(listOf(listOf(60, 64, 67)), heard)
    }

    @Test
    fun aSingleDottedNoteKeepsItsOwnWay() {
        val heard = mutableListOf<List<Int>>()
        val added = mutableListOf<Note>()
        writeDotted(chord.take(1), NoteClip(16, emptyList()), PianoRollActions(add = { added += it }), hear = { heard += it })
        assertEquals(chord.take(1), added)
        // The app's own note writing sounds it already: not twice.
        assertEquals(emptyList<List<Int>>(), heard)
    }
}
