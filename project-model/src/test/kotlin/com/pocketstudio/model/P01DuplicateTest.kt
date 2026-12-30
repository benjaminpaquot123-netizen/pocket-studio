package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-01, « Dupliquer » : R-10-cheval and R-10-boucle1. */
class P01DuplicateTest {
    private val t = NoteClip.TICKS_PER_STEP
    private val bar = 16 * t

    private fun starts(r: NoteEdits.Result) = r.selection.map { it.start / t }.sorted()

    /** « Je duplique une phrase à cheval sur une barre : la copie suit, sans mesure vide entre les deux. » */
    @Test
    fun aPhraseAcrossABarLineIsFollowedByItsCopy() {
        val phrase = listOf(8, 12, 16, 20).map { Note(it * t, 4 * t, 60) }
        val r = NoteEdits.duplicate(NoteClip(steps = 64, notes = phrase), phrase.toSet(), bar)
        assertEquals("the copy starts where the phrase ends", listOf(24, 28, 32, 36), starts(r))
        val short = listOf(12, 20).map { Note(it * t, 4 * t, 60) }
        assertEquals("each note keeps its place in its bar", listOf(28, 36), starts(NoteEdits.duplicate(NoteClip(steps = 64, notes = short), short.toSet(), bar)))
    }

    /** Fresh review: a last note held long over the bar line is not cut by the copy: it waits for the next bar. */
    @Test
    fun aLongNoteHeldAtTheEndKeepsItsLength() {
        val phrase = listOf(Note(8 * t, 4 * t, 60), Note(20 * t, 12 * t, 60))
        val r = NoteEdits.duplicate(NoteClip(steps = 64, notes = phrase), phrase.toSet(), bar)
        assertEquals("the phrase itself", phrase, r.clip.notes.filter { it.start < 32 * t }.sortedBy { it.start }.map { it.copy(played = null) })
        assertEquals("less than a bar between the two", listOf(40, 52), starts(r))
    }

    /** Second fresh review: nor is a last note that would lose a whole beat. */
    @Test
    fun aLastNoteLosesNoWholeBeat() {
        val phrase = listOf(Note(8 * t, 4 * t, 60), Note(20 * t, 8 * t, 60))
        assertEquals(listOf(40, 52), starts(NoteEdits.duplicate(NoteClip(steps = 64, notes = phrase), phrase.toSet(), bar)))
    }

    /** The bars chosen by their numbers stay whole bars: two of them, two bars later. */
    @Test
    fun barsChosenByTheirNumbersStillMoveAsBars() {
        val phrase = listOf(Note(8 * t, 4 * t, 60), Note(20 * t, 4 * t, 60))
        assertEquals(listOf(40, 52), starts(NoteEdits.duplicate(NoteClip(steps = 64, notes = phrase), phrase.toSet(), bar, wholeBar = true)))
    }

    /** « Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». » */
    @Test
    fun aLoopOfOneBarGrowsForTheCopy() {
        val phrase = listOf(0, 4, 8, 12).map { Note(it * t, 4 * t, 60) }
        val clip = NoteClip(steps = 16, notes = phrase)
        val r = NoteEdits.duplicate(clip, phrase.toSet(), bar)
        assertEquals("as « Coller » grows it", NoteEdits.pasteOnBar(clip, NoteEdits.toClipboard(phrase.toSet(), bar)!!, 1, bar).clip.steps, r.clip.steps)
        assertEquals(32, r.clip.steps)
        assertEquals(listOf(16, 20, 24, 28), starts(r))
        assertEquals(0, r.dropped)
    }

    /** 12 steps a bar in 3/4; a last note ringing past the line adds no bar; a copy that fits changes no length. */
    @Test
    fun theLoopGrowsByTheBarsTheCopyNeedsOnly() {
        val waltz = listOf(0, 8).map { Note(it * t, 4 * t, 60) }
        assertEquals(24, NoteEdits.duplicate(NoteClip(steps = 12, notes = waltz), waltz.toSet(), 12 * t).clip.steps)
        val ringing = listOf(Note(0, 4 * t, 60), Note(12 * t, 6 * t, 64))
        assertEquals(32, NoteEdits.duplicate(NoteClip(steps = 16, notes = ringing), ringing.toSet(), bar).clip.steps)
        val short = listOf(Note(0, 4 * t, 60))
        assertEquals(16, NoteEdits.duplicate(NoteClip(steps = 16, notes = short), short.toSet(), bar).clip.steps)
    }

    /** The longest loop cannot grow: what found no place is counted, for the screen to say it. */
    @Test
    fun theLongestLoopSaysWhatFoundNoPlace() {
        val last = Note((NoteClip.MAX_STEPS - 8) * t, 8 * t, 60)
        val r = NoteEdits.duplicate(NoteClip(steps = NoteClip.MAX_STEPS, notes = listOf(last)), setOf(last), bar)
        assertEquals(NoteClip.MAX_STEPS, r.clip.steps)
        assertEquals(1, r.dropped)
    }
}
