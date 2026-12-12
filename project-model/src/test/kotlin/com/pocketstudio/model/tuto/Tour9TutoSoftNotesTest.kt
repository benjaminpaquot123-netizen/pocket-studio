package com.pocketstudio.model.tuto

import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tuto restes 2 (sweep « vélocité non vérifiée », the 8 note steps): a bass, pad or lead step whose words, at the
 * level shown, ask for softer notes (« paires fort/doux », « la 2e plus douce », « deux plus forts ») ticked with every
 * note at the same strength. Same rule as the drums' soft hits: the step ticks only once its soft notes are softer
 * than its loud ones, and the panel then says how (the « Force » lane under the grid).
 */
class Tour9TutoSoftNotesTest {
    private val softWords = Regex("""vélocité|\bdoux\b|\bdouces?\b|fantômes?|plus forts?\b|accent|nuance""", RegexOption.IGNORE_CASE)

    @Test
    fun aNoteStepAskingSofterNotesDoesNotTickWithEveryNoteAlike() {
        val failed = mutableListOf<String>()
        var checked = 0
        val seen = mutableListOf<String>()
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s0 in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (!s0.check.startsWith("notes:") || s0.check == "notes:acid") continue
                    if (!softWords.containsMatchIn(s0.textFor(level))) continue
                    val s = s0.copy(shownAt = level)
                    val role = TutoChecks.argOf(s.check)
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) { failed += "$style/$level/${s.id}: « Montre-moi » does not tick"; continue }
                    val id = TutoChecks.trackFor(shown, role)!!
                    val notes = shown.track(id).notes
                    val top = notes.notes.maxOf { it.velocity }
                    if (notes.notes.none { it.velocity <= top - 0.15f }) continue
                    val flat = shown.withTrack(shown.track(id).copy(notes = notes.copy(notes = notes.notes.map { it.copy(velocity = top) })))
                    checked++; seen += "$style/$level/${s.id}"
                    if (TutoChecks.done(s, flat, target)) failed += "$style/$level/${s.id}: ticks with every note alike"
                    else if (!TutoChecks.onlySoftnessMissing(s, flat, target)) failed += "$style/$level/${s.id}: nothing says only the softness is missing"
                }
            }
        }
        // tech_house, amapiano, pop bass; disco, lofi pad; jersey_club lead (liquid_dnb « pompe douce », disco lead « descend doucement »: no nuance asked).
        assertTrue("only $seen", checked >= 6)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }

    @Test
    fun softerNotesTickEvenWhenTheLoudOnesAreRaisedInstead() {
        // The user may raise the loud notes rather than lower the soft ones: still a nuance, the step ticks.
        val target = TutoTarget.of("disco")!!
        val s = TutoCourse.of("disco")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.single { it.id == "pad_do" }.copy(shownAt = TutoLevel.Pro)
        val shown = TutoChecks.show(s, target.blank(), target)!!
        val id = TutoChecks.trackFor(shown, "pad")!!
        val notes = shown.track(id).notes
        val top = notes.notes.maxOf { it.velocity }
        val raised = notes.notes.map { if (it.velocity > top - 0.15f) it.copy(velocity = 1f) else it.copy(velocity = 0.85f) }
        assertTrue(TutoChecks.done(s, shown.withTrack(shown.track(id).copy(notes = notes.copy(notes = raised))), target))
    }

    @Test
    fun aNoteStepWhoseWordsDoNotAskForItTicksWithEveryNoteAlike() {
        // Facile words of disco pad_do say nothing of strength: every note at the default strength ticks.
        val target = TutoTarget.of("disco")!!
        val s = TutoCourse.of("disco")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.single { it.id == "pad_do" }.copy(shownAt = TutoLevel.Facile)
        assertFalse(softWords.containsMatchIn(s.textFor(TutoLevel.Facile)))
        val shown = TutoChecks.show(s, target.blank(), target)!!
        val id = TutoChecks.trackFor(shown, "pad")!!
        val notes = shown.track(id).notes
        assertTrue(TutoChecks.done(s, shown.withTrack(shown.track(id).copy(notes = notes.copy(notes = notes.notes.map { it.copy(velocity = 0.85f) }))), target))
    }
}
