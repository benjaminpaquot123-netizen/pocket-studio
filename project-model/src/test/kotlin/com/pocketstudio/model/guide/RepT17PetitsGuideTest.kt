package com.pocketstudio.model.guide

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-T17-PETITS, the Guide's own words and figures (tour 17). */
class RepT17PetitsGuideTest {
    private val song: Project by lazy {
        val style = StarterWizard.style("jump_up")!!
        GuideActions.withBaseline(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }))
    }

    private fun raw(p: Project) = GuideAnalyzer.analyze(p).percent

    /** The song before its lead has a note: the lead is what gets added. */
    private fun Project.withoutLead(): Project {
        val lead = guideTracks().first { it.role == GuideRoles.LEAD }.key.removePrefix("inst:").toInt()
        return copy(scenes = scenes.map { s -> s.copy(trackNotes = s.trackNotes - lead) }, tracks = tracks.map { if (it.id == lead) it.copy(notes = NoteClip()) else it })
    }

    /** T17-61: an added melody brings cards to decide: the percentage stays where it was (seen: 44 % then 43 %). */
    @Test
    fun thePercentageDoesNotDropWhenSomethingIsAdded() {
        // Some of the plan decided, as when one works with the Guide.
        var p = song.withoutLead()
        GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.dropLast(4).forEach { p = GuideActions.skip(p, it.card.id, 500L) }
        val added = song.copy(guide = p.guide)
        val progress = GuideProgress()
        val style = GuideLibrary.forProject(p).style
        val before = progress.shown(p, style, raw(p))
        assertEquals("the first figure is the plan's", raw(p), before)
        assertTrue("the plan alone would drop: ${raw(p)} then ${raw(added)}", raw(added) < raw(p))
        assertEquals("the figure held", before, progress.shown(added, style, raw(added)))
        // Deciding goes on from there, never back.
        val next = GuideAnalyzer.analyze(added).next!!.card.id
        val decided = GuideActions.skip(added, next, 600L)
        assertTrue(progress.shown(decided, style, raw(decided)) >= before)
        // The melody taken away again: the plan's own figure.
        val gone = p.copy(guide = decided.guide)
        assertEquals(raw(gone), progress.shown(gone, style, raw(gone)))
    }

    /** A choice undone, or something taken away, may bring it down: the figure stays honest. */
    @Test
    fun aChoiceUndoneBringsThePercentageDown() {
        val undone = song
        var p = undone
        val ids = GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.take(4).map { it.card.id }
        ids.forEach { p = GuideActions.skip(p, it, 500L) }
        val progress = GuideProgress()
        val style = GuideLibrary.forProject(p).style
        val high = progress.shown(p, style, raw(p))
        assertTrue(raw(undone) < high)
        assertEquals(raw(undone), progress.shown(undone, style, raw(undone)))
    }
}
