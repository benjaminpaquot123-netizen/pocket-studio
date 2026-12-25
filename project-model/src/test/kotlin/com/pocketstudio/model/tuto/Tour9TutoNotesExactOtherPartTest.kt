package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Review of tuto fix 0.22.1: a note step judged exact (U6) must read one part, not every part's notes laid together.
 * Once another part holds other notes on the same track (the Drop 2's bass moved up, or the user's edits there), the
 * step written right in its own part stayed « not done », and going back to it unticked it for good (no « Bravo »).
 */
class Tour9TutoNotesExactOtherPartTest {
    private val t = NoteClip.TICKS_PER_STEP

    private fun ready(step: TutoStep, target: TutoTarget): Pair<Project, Int>? {
        var p = target.blank()
        repeat(6) {
            val need = TutoChecks.need(step, p, target) ?: return@repeat
            if (need is TutoNeed.Copy) return@repeat
            p = TutoChecks.fulfil(need, step, p, target)?.first ?: return@repeat
        }
        return TutoChecks.trackFor(p, TutoChecks.followRole(step))?.let { p to it }
    }

    /** [p] with [mine] on track [id] in the part shown (A), and a part B whose same track plays [other]. */
    private fun twoParts(p: Project, id: Int, mine: List<Note>, other: List<Note>): Project {
        val q = p.withTrack(p.track(id).copy(notes = p.track(id).notes.copy(notes = mine)))
        val a = q.currentSceneContent()
        val b = Scene("B", trackNotes = a.trackNotes + (id to NoteClip(notes = other)), synthNotes = if (id == 0) NoteClip(notes = other) else a.synthNotes)
        return q.copy(scene = 0, scenes = listOf(a, b))
    }

    private fun steps() = TutoCourse.STYLES.flatMap { style ->
        val target = TutoTarget.of(style)!!
        TutoCourse.of(style)!!.chapters.flatMap { it.steps }
            .filter { it.check.startsWith("notes:") && it.check != "notes:acid" }
            .mapNotNull { step ->
                val line = TutoChecks.lineOf(step, target) ?: return@mapNotNull null
                val own = line.filter { step.length <= 0 || it.start < step.length * t }
                if (own.isEmpty()) null else Triple("$style/${step.id}", step to target, own)
            }
    }

    @Test
    fun otherNotesInAnotherPartLeaveTheStepDone() {
        val bad = ArrayList<String>()
        var seen = 0
        for ((name, st, own) in steps()) {
            val (step, target) = st
            val (p, id) = ready(step, target) ?: continue
            seen++
            // Part B: the same line moved up (the Drop 2's new bass), so every start is taken by another pitch.
            val moved = own.map { it.copy(pitch = it.pitch + 2) }
            val q = twoParts(p, id, own, moved)
            if (!TutoChecks.done(step, q, target)) bad += "$name: not done once another part holds other notes"
            if (TutoPlay.takenBack(step, q, target)) bad += "$name: unticked when shown again"
        }
        assertTrue("some note steps were read", seen > 10)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun aWrongNoteInItsOwnPartIsStillRefused() {
        val bad = ArrayList<String>()
        var seen = 0
        for ((name, st, own) in steps()) {
            val (step, target) = st
            val (p, id) = ready(step, target) ?: continue
            val pairs = own.map { it.pitch to it.start }.toSet()
            val first = own.minBy { it.start }
            val wrong = (1..12).map { first.copy(pitch = first.pitch + it) }.first { (it.pitch to it.start) !in pairs }
            seen++
            // Part A holds a wrong note beside the line, part B no note: the wrong note is still seen.
            if (TutoChecks.done(step, twoParts(p, id, own + wrong, emptyList()), target)) bad += "$name: done with a wrong note in its part"
        }
        assertTrue("some note steps were read", seen > 10)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
