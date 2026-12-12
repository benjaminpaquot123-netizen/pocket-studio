package com.pocketstudio.model.tuto

import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, T21 (grave, chapter 5 Pro): the techno bass's bar 4 is bar 1's six F2 and two more notes (Gb2, F3). It
 * repeated no earlier bar whole, so « Copier » stopped before it and the six F2 were placed again by hand. A bar
 * sharing at least half its notes with an earlier one gets them from « Copier »; only its own notes stay dotted.
 */
class Tour9TutoCopySharedNotesTest {
    private val t = com.pocketstudio.model.NoteClip.TICKS_PER_STEP
    private val bar = TutoChecks.BAR_TICKS

    /** [step]'s project with its track (and whatever it needs first but « Copier »), the track's id. */
    private fun ready(step: TutoStep, target: TutoTarget): Pair<Project, Int> {
        var p = target.blank()
        repeat(6) {
            val need = TutoChecks.need(step, p, target) ?: return@repeat
            if (need is TutoNeed.Copy) return@repeat
            p = TutoChecks.fulfil(need, step, p, target)?.first ?: return@repeat
        }
        val id = TutoChecks.trackFor(p, TutoChecks.followRole(step)) ?: error("${step.id}: no track")
        return p to id
    }

    private fun write(p: Project, id: Int, notes: List<Note>) =
        p.withTrack(p.track(id).copy(notes = p.track(id).notes.copy(notes = notes)))

    @Test
    fun technoBassBar4GetsBar1sNotesFromCopy() {
        val target = TutoTarget.of("techno")!!
        val step = TutoCourse.of("techno")!!.chapters.flatMap { it.steps }.first { it.id == "bass_end" }
        val line = TutoChecks.lineOf(step, target)!!
        val (p0, id) = ready(step, target)
        val p = write(p0, id, line.filter { it.start < bar })
        // « Copier » is offered and writes bars 2 to 4: bar 4's six F2 among them.
        assertTrue("Copy offered", TutoChecks.need(step, p, target) is TutoNeed.Copy)
        val copied = TutoChecks.fulfil(TutoNeed.Copy(TutoChecks.followRole(step)), step, p, target)!!.first
        val mine = copied.track(id).notes.notes
        val bar4 = line.filter { it.start / bar == 3 }
        val left = bar4.filter { n -> mine.none { it.pitch == n.pitch && it.start == n.start } }
        assertEquals("only bar 4's own notes left: ${left.map { it.pitch to it.start / t }}",
            setOf(42 to 61, 53 to 62), left.map { it.pitch to it.start / t }.toSet())
        // They are what the step dots now (not « Copier » again).
        assertTrue("no second Copy", TutoChecks.need(step, copied, target) !is TutoNeed.Copy)
    }

    /**
     * Every course: a bar sharing half its notes with an earlier bar, reached by a run of « Copier » (the bars just
     * before it repeat earlier ones), gets them from that same touch once the bars written by hand are there.
     */
    @Test
    fun everyCourseCopiesTheSharedNotes() {
        val misses = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (step in TutoCourse.of(style)!!.chapters.flatMap { it.steps }.filter { it.check.startsWith("notes:") && it.check != "notes:acid" }) {
                val line = TutoChecks.lineOf(step, target) ?: continue
                val bars = TutoChecks.lineBars(line, TutoChecks.followKey(step, target), target.floorOf(TutoChecks.followRole(step)))
                // Computed here, not read from lineBars: the bar's notes found at the same place in an earlier bar.
                fun shape(k: Int) = bars[k].notes.map { Triple(it.pitch, it.start - k * bar, it.length) }.toSet()
                fun shared(k: Int) = (0 until k).map { a -> bars[k].notes.filter { Triple(it.pitch, it.start - k * bar, it.length) in shape(a) } }.maxByOrNull { it.size }.orEmpty()
                fun partly(k: Int) = bars[k].from == null && bars[k].notes.isNotEmpty() && shared(k).isNotEmpty() && shared(k).size * 2 >= bars[k].notes.size
                // Where the run of copies before the bar starts (its first repeated bar after the last bar written by hand).
                fun runStart(k: Int): Int? {
                    var s = k
                    while (s > 0 && (bars[s - 1].from != null || bars[s - 1].notes.isEmpty())) s--
                    return s.takeIf { it < k && bars[it].from != null }
                }
                val b = bars.indices.firstOrNull { k -> partly(k) && runStart(k) != null } ?: continue
                val start = runStart(b)!!
                // A step cut short (« la mesure 1 ») is done before the run: the next step of the line owns it.
                if (step.length > 0 && step.length * t <= start * bar) continue
                val sharedNotes = shared(b)
                seen++
                val (p0, id) = runCatching { ready(step, target) }.getOrElse { continue }
                val p = write(p0, id, line.filter { it.start / bar < start })
                val need = TutoChecks.need(step, p, target)
                if (need !is TutoNeed.Copy) { misses += "$style/${step.id} bar ${start + 1}: no Copy ($need)"; continue }
                val mine = TutoChecks.fulfil(need, step, p, target)!!.first.track(id).notes.notes
                val missing = sharedNotes.filter { n -> mine.none { it.pitch == n.pitch && it.start == n.start } }
                if (missing.isNotEmpty()) misses += "$style/${step.id} bar ${b + 1}: ${missing.size} shared notes not copied"
                val ownLeft = bars[b].notes.filter { n -> mine.none { it.pitch == n.pitch && it.start == n.start } }
                if (ownLeft.size != bars[b].notes.size - sharedNotes.size) misses += "$style/${step.id} bar ${b + 1}: ${ownLeft.size} left, not its own notes"
            }
        }
        assertTrue("no course with a partly repeated bar", seen > 0)
        assertTrue(misses.joinToString("\n"), misses.isEmpty())
    }
}
