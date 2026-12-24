package com.pocketstudio.model.tuto

import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-53: what the tutorial checks on the song's parts, the 303's empty cells and a « discret » hit. */
class C18t53TutoChecksTest {

    /** The course of [style] played by its buttons up to [id] (excluded), and that step as shown at [level]. */
    private fun upTo(style: String, level: TutoLevel, id: String): Triple<Project, TutoStep, TutoTarget> {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
            if (s.id == id) return Triple(p, s, target)
            var n = 0
            while (!TutoChecks.done(s, p, target) && ++n < 12) {
                val need = TutoChecks.need(s, p, target)
                p = (need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target, level) ?: break).sanitized()
            }
        }
        error("$style: no step $id")
    }

    private val acid = TutoTarget.of("acid_techno")!!
    private val acidStep = TutoStep(id = "x", text = "", check = "notes:acid")

    /** V1-256: « La dernière case de la 303 est fausse : le tuto la signale et attend avant « Bravo ». » */
    @Test
    fun aNoteOnACellLeftEmptyIsSaidAndAwaited() {
        val line = acid.acid!!
        val right = acid.blank().copy(acid = line)
        assertTrue("the line itself", TutoChecks.done(acidStep, right, acid))
        assertEquals(null, TutoChecks.acidToFix(right, acid))
        val empty = (0 until line.length).last { !line.steps[it].gate }
        val wrong = right.copy(acid = line.withStep(empty, AcidStep(gate = true)))
        assertFalse("a note too many: not the line asked", TutoChecks.done(acidStep, wrong, acid))
        assertEquals("said, the step by its place", listOf(empty), TutoChecks.acidToFix(wrong, acid)?.extra)
        // « Montre-moi » takes it away: never a step it cannot finish.
        val shown = generateSequence(wrong) { q -> TutoChecks.show(acidStep, q, acid)?.takeIf { !TutoChecks.done(acidStep, q, acid) } }.take(10).last()
        assertTrue("« Montre-moi » finishes the line", TutoChecks.done(acidStep, shown, acid))
    }

    /** V1-256: a longer line of the user's keeps its own bars after the ones asked. */
    @Test
    fun theBarsAfterTheLineAskedStayTheUsers() {
        val line = acid.acid!!
        val longer = line.copy(length = line.length * 2, steps = List(line.length * 2) { i -> if (i == line.length + 3) AcidStep(gate = true) else line.steps.getOrNull(i) ?: AcidStep() }).sanitized()
        assertTrue("a longer line exists: ${line.length} -> ${longer.length}", longer.length > line.length)
        assertTrue(TutoChecks.done(acidStep, acid.blank().copy(acid = longer), acid))
    }

    /** V1-260: « Je pose le clap « discret » à 100 % : le tuto me dit de baisser sa force. » */
    @Test
    fun aDiscreetClapAtFullStrengthIsNotRightYet() {
        var seen = 0
        for (id in TutoCourse.STYLES) {
            val target = TutoTarget.of(id) ?: continue
            for (level in TutoLevel.entries) for (s in TutoCourse.of(id)!!.chaptersFor(level).flatMap { it.steps }) {
                if (!s.check.startsWith("lane:") || TutoChecks.wordsOf(s).none { DISCREET.containsMatchIn(it) }) continue
                val role = s.check.substringAfter(':').substringBefore(':')
                // Only a line the course itself plays softer.
                if (StarterWizard.hits(target.line(role, TutoChecks.partOf(s)) ?: continue, 16).values.none { it.velocity < TutoChecks.SOFT_LINE }) continue
                val (before, step, _) = upTo(id, level, s.id)
                val played = TutoChecks.show(step, before, target, level)!!
                assertTrue("$id $level ${s.id}: played as shown", TutoChecks.done(step, played, target))
                val loud = played.copy(drums = played.drums.copy(lanes = played.drums.lanes.mapIndexed { i, l ->
                    if (i !in TutoChecks.lanesOf(role, target)) l else l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) })
                }))
                assertFalse("$id $level ${s.id}: at 100 %, not right yet", TutoChecks.done(step, loud, target))
                assertTrue("$id $level ${s.id}: only its strength is missing", TutoChecks.onlySoftnessMissing(step, loud, target))
                seen++
            }
        }
        assertTrue("the gabber's clap among them", seen > 0)
    }

    private companion object {
        val DISCREET = Regex("""\bdiscr(?:et|ète)s?\b""", RegexOption.IGNORE_CASE)
    }
}
