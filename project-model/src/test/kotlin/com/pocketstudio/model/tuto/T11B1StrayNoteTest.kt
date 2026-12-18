package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, B1 (seat Bd, house, chap. 5 bass): « Quand toutes les notes pointillées sont posées, l'étape est validée. »
 * Every dotted note written plus one touch beside them: the roll said « Motif posé ! » with « Copier », the touch on it
 * copied the wrong note too and the step never ticked. A wrong note in the step's bars is not a motif done.
 */
class T11B1StrayNoteTest {
    private val style = "house"
    private val level = TutoLevel.Facile
    private val target = TutoTarget.of(style)!!
    private val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
    private val step = steps.first { it.id == "bass_do" }

    /** The course played up to the bass step, its track made, its dotted notes written as a finger does. */
    private fun dotted(): Pair<Project, Int> {
        var p = target.blank()
        for (s in steps.takeWhile { it != step }) if (!(s.manual || s.listening || s.check == "shared")) p = TutoPlay.play(s, p, target, level).project
        p = TutoChecks.fulfil(TutoChecks.need(step, p, target, null, level)!!, step, p, target, level)!!.first
        val (id, ghosts) = TutoKind.of(step.check).ghosts(step, p, target)!!
        val t = p.track(id)
        return p.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes + ghosts.map { it.copy(velocity = 0.85f) }))) to id
    }

    @Test
    fun allDottedNotesWrittenTicksTheStep() {
        val (p, _) = dotted()
        assertTrue(TutoChecks.done(step, p, target, null))
    }

    @Test
    fun aWrongNoteBesideThemIsNotOfferedAsAMotifToCopy() {
        val (p, id) = dotted()
        val t = p.track(id)
        val q = p.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes + Note(24, 24, 47))))
        assertFalse(TutoChecks.done(step, q, target, null))
        // « Copier » would copy the wrong note along and leave the step undone: not offered.
        assertNotEquals(TutoNeed.Copy("bass"), TutoChecks.need(step, q, target, null, level))
    }
}
