package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot T18-10, V2-072: « Je duplique ma phrase d'une mesure et elle repart sur la mesure 2. » */
class T1810DuplicateTest {
    private val t = NoteClip.TICKS_PER_STEP

    private fun starts(clip: NoteClip, chosen: Set<Note>, barSteps: Int = 16) =
        NoteEdits.duplicate(clip, chosen, barSteps * t).selection.map { it.start / t }.sorted()

    /** The seat's: two chords in bar 1, chosen by its number; the last one ends before the bar does. */
    @Test
    fun aPhraseOfOneBarStartsAgainOnBarTwo() {
        val phrase = listOf(0, 8).flatMap { at -> listOf(60, 64, 67).map { Note(at * t, 4 * t, it) } }
        assertEquals(listOf(16, 16, 16, 24, 24, 24), starts(NoteClip(steps = 32, notes = phrase), phrase.toSet()))
    }

    @Test
    fun aPhraseStartingAfterTheBeatKeepsItsPlaceInTheBar() {
        val phrase = listOf(Note(2 * t, 2 * t, 60), Note(12 * t, 2 * t, 64))
        assertEquals(listOf(18, 28), starts(NoteClip(steps = 32, notes = phrase), phrase.toSet()))
    }

    @Test
    fun aLastNoteRingingPastTheBarDoesNotSkipOne() {
        val phrase = listOf(Note(0, 4 * t, 60), Note(12 * t, 6 * t, 64))
        assertEquals(listOf(16, 28), starts(NoteClip(steps = 64, notes = phrase), phrase.toSet()))
    }

    @Test
    fun twoBarsStartAgainOnBarThree() {
        val phrase = listOf(Note(0, 4 * t, 60), Note(20 * t, 4 * t, 64))
        assertEquals(listOf(32, 52), starts(NoteClip(steps = 64, notes = phrase), phrase.toSet()))
    }

    @Test
    fun aBarOfThreeBeatsIsTwelveSteps() {
        val phrase = listOf(Note(0, 2 * t, 60), Note(8 * t, 2 * t, 64))
        assertEquals(listOf(12, 20), starts(NoteClip(steps = 48, notes = phrase), phrase.toSet(), barSteps = 12))
    }

    /** Half a bar or less: right behind, as before (a motif repeated inside its bar). */
    @Test
    fun aShortMotifIsStillCopiedRightBehind() {
        val motif = listOf(Note(0, 4 * t, 60), Note(4 * t, 4 * t, 64))
        assertEquals(listOf(8, 12), starts(NoteClip(steps = 32, notes = motif), motif.toSet()))
        val last = Note(12 * t, 4 * t, 60)
        assertEquals(listOf(16), starts(NoteClip(steps = 32, notes = listOf(last)), setOf(last)))
    }
}
