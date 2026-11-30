package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, series 2 (U6, U7): a note step took wrong notes beside its dotted ones (« mes notes tombent à côté et le tuto
 * les accepte »), and a chord step must hold every note of each chord. In every course, every note step: its dotted
 * notes alone are done; the same with one wrong note more is not; a chord step with one note of each chord is not.
 */
class Tour9TutoNotesExactTest {
    private val t = com.pocketstudio.model.NoteClip.TICKS_PER_STEP

    private fun ready(step: TutoStep, target: TutoTarget): Pair<Project, Int>? {
        var p = target.blank()
        repeat(6) {
            val need = TutoChecks.need(step, p, target) ?: return@repeat
            if (need is TutoNeed.Copy) return@repeat
            p = TutoChecks.fulfil(need, step, p, target)?.first ?: return@repeat
        }
        return TutoChecks.trackFor(p, TutoChecks.followRole(step))?.let { p to it }
    }

    private fun write(p: Project, id: Int, notes: List<Note>) =
        p.withTrack(p.track(id).copy(notes = p.track(id).notes.copy(notes = notes)))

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
    fun aWrongNoteBesideTheDottedOnesIsRefused() {
        val bad = ArrayList<String>()
        var seen = 0
        for ((name, st, own) in steps()) {
            val (step, target) = st
            val (p, id) = ready(step, target) ?: continue
            if (!TutoChecks.done(step, write(p, id, own), target)) { bad += "$name: its dotted notes alone are not done"; continue }
            val pairs = own.map { it.pitch to it.start }.toSet()
            val first = own.minBy { it.start }
            val wrong = (1..12).map { first.copy(pitch = first.pitch + it) }.first { (it.pitch to it.start) !in pairs }
            seen++
            if (TutoChecks.done(step, write(p, id, own + wrong), target)) bad += "$name: done with a wrong note (${wrong.pitch} at step ${wrong.start / t})"
        }
        assertTrue("some note steps were read", seen > 10)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun aChordWithOneNoteIsNotDone() {
        val bad = ArrayList<String>()
        var seen = 0
        for ((name, st, own) in steps()) {
            val (step, target) = st
            val chords = own.groupBy { it.start }
            if (chords.values.none { it.size > 1 }) continue
            val (p, id) = ready(step, target) ?: continue
            seen++
            val lows = chords.values.map { c -> c.minBy { it.pitch } }
            if (TutoChecks.done(step, write(p, id, lows), target)) bad += "$name: done with one note per chord"
            // One chord short of a note, the others whole.
            val short = own - chords.values.first { it.size > 1 }.maxBy { it.pitch }
            if (TutoChecks.done(step, write(p, id, short), target)) bad += "$name: done with a chord short of a note"
        }
        assertTrue("some chord steps were read", seen > 0)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
