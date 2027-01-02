package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot P01-C, SONS-64 (tuto part): « Une note trop courte ne valide pas l'étape ; la note tirée jusqu'à la longueur de
 * la cible la valide. » Boom bap, « À toi : écris la note longue de la mesure 2 »: a short note at the long dotted
 * note's start and pitch ticked the step, its length was not read.
 */
class P01CLongNoteLengthTest {
    private val style = "boom_bap"
    private val level = TutoLevel.Facile
    private val target = TutoTarget.of(style)!!
    private val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
    private val step = steps.first { it.id == "lead_2" }

    /** The course played up to the long note's step, its answer shown (« Montre-moi »), its longest note [cut] to that length (ticks). */
    private fun written(cut: Int?): Project {
        var p = target.blank()
        for (s in steps.takeWhile { it != step }) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        p = TutoChecks.show(step, p, target)!!
        val t = p.track(TutoChecks.trackFor(p, "lead")!!)
        val long = t.notes.notes.filter { it.start >= 16 * NoteClip.TICKS_PER_STEP && it.start < 32 * NoteClip.TICKS_PER_STEP }.maxBy { it.length }
        assertTrue("the step has a long dotted note: $long", long.length > NoteClip.TICKS_PER_STEP)
        val notes = t.notes.notes.map { if (it === long && cut != null) it.copy(length = cut) else it }
        return p.withTrack(t.copy(notes = t.notes.copy(notes = notes)))
    }

    @Test
    fun aShortNoteOnTheLongTargetDoesNotTickTheStep() =
        assertFalse(TutoChecks.done(step, written(NoteClip.TICKS_PER_STEP), target, null))

    @Test
    fun theNoteDrawnToTheTargetsLengthTicksTheStep() =
        assertTrue(TutoChecks.done(step, written(null), target, null))
}
