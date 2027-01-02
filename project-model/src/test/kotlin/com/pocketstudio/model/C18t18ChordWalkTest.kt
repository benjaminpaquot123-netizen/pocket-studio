package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-18, C18-notes-05: « monter puis redescendre une note d'un accord rend l'accord entier. » */
class C18t18ChordWalkTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val low = Note(0, t, 72, 0.8f)
    private val high = Note(0, 2 * t, 73, 0.5f)
    private val clip = NoteClip(steps = 16, notes = listOf(low, high))

    private fun walk(from: NoteClip, chosen: Set<Note>, vararg by: Int) =
        by.fold(NoteEdits.Result(from, chosen)) { r, s -> NoteEdits.transpose(r.clip, r.selection, s) }

    @Test
    fun upThenDownGivesTheWholeChordBack() = assertEquals(NoteEdits.Result(clip, setOf(low)), walk(clip, setOf(low), 1, -1))

    /** The note walks past its neighbour: both are there on the other side. */
    @Test
    fun aNoteWalksPastItsNeighbour() {
        val r = walk(clip, setOf(low), 1, 1)
        assertEquals(listOf(high, low.copy(pitch = 74)), r.clip.notes)
        assertEquals(setOf(low.copy(pitch = 74)), r.selection)
        assertEquals(clip.notes, walk(clip, setOf(low), 1, 1, -1, -1).clip.notes)
    }

    /** Two neighbours on its way, one after the other. */
    @Test
    fun aNoteWalksOverTwoNeighbours() {
        val three = clip.copy(notes = clip.notes + Note(0, t, 74))
        assertEquals(three.notes, walk(three, setOf(low), 1, 1, -1, -1).clip.notes)
        assertEquals(listOf(73, 74, 75), walk(three, setOf(low), 1, 1, 1).clip.notes.map { it.pitch })
    }

    /** On its neighbour it is one note with it, as before (RepSyntheRollTest): the longer and the louder, chosen. */
    @Test
    fun onItsNeighbourTheyAreOneNoteChosen() {
        val r = walk(clip, setOf(low), 1)
        assertEquals(listOf(Note(0, 2 * t, 73, 0.8f)), r.clip.notes)
        assertEquals(r.clip.notes.toSet(), r.selection)
    }

    /** Anything else done in between: the two notes made one stay one. */
    @Test
    fun controlAnotherEditInBetweenMakesItFinal() {
        val up = walk(clip, setOf(low), 1)
        val louder = NoteEdits.setVelocity(up.clip, up.selection, 1f)
        assertEquals(1, walk(louder.clip, louder.selection, -1).clip.notes.size)
        assertEquals(1, walk(up.clip.add(Note(4 * t, t, 60)), up.selection, -1).clip.notes.count { it.start == 0 })
    }

    /** The walk is not in the file, and the clip read back is equal. */
    @Test
    fun controlTheWalkIsNotSaved() {
        val up = walk(clip, setOf(low), 1).clip
        val json = kotlinx.serialization.json.Json.encodeToString(NoteClip.serializer(), up)
        assertEquals(json, kotlinx.serialization.json.Json.encodeToString(NoteClip.serializer(), NoteClip(16, up.notes)))
        assertEquals(up, kotlinx.serialization.json.Json.decodeFromString(NoteClip.serializer(), json))
    }
}
