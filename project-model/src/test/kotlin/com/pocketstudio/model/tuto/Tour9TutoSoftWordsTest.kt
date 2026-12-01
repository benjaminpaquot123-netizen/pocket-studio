package com.pocketstudio.model.tuto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot 5 (tuto restes, T14 everywhere): a drum step whose words, at the level shown, ask for softer hits (« un coup
 * doux », « fantômes », « plus forts sur les temps ») ticked with every hit at 100 %: only the steps naming the
 * « Doux » button in both levels checked the strength. Acceptance: when the consigne asks for softer hits, the step
 * ticks only once they are softer, and the panel then says how (long press › « Doux »).
 */
class Tour9TutoSoftWordsTest {
    private val softWords = Regex("""vélocité|\bdoux\b|\bdouces?\b|fantômes?|plus forts?\b|accent|nuance""", RegexOption.IGNORE_CASE)

    @Test
    fun aStepAskingSofterHitsInItsWordsDoesNotTickAtFullStrength() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
                for ((i, s) in all.withIndex()) {
                    if (!s.check.startsWith("lane:") || !softWords.containsMatchIn(s.textFor(level))) continue
                    // A later « velocity:<role> » step teaches the softness: this one lays the line, the later one the strength.
                    if (all.drop(i + 1).any { it.check == "velocity:" + TutoChecks.argOf(s.check) }) continue
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) continue
                    val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                    val soft = shown.drums.lanes[lane].hits.filterValues { it.velocity < 0.5f }.keys
                    if (soft.isEmpty()) continue
                    val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { i, l ->
                        if (i != lane) l else l.copy(hits = l.hits.mapValues { (k, h) -> if (k in soft) h.copy(velocity = 1f) else h })
                    }))
                    checked++
                    if (TutoChecks.done(s, loud, target)) failed += "$style/$level/${s.id}: ticks at 100 %"
                    else if (!TutoChecks.onlySoftnessMissing(s, loud, target)) failed += "$style/$level/${s.id}: nothing says only the softness is missing"
                }
            }
        }
        assertTrue("no step checked", checked > 20)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }

    @Test
    fun aStepWhoseWordsDoNotAskForItTicksAtAnyStrength() {
        // Facile words of afro_house kick_do say nothing of softness (Pro's do): Facile ticks with loud hits.
        val target = TutoTarget.of("afro_house")!!
        val facile = TutoCourse.of("afro_house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.single { it.id == "kick_do" }
        assertFalse(softWords.containsMatchIn(facile.textFor(TutoLevel.Facile)))
        val shown = TutoChecks.show(facile, target.blank(), target)!!
        val lane = TutoChecks.laneOf(TutoChecks.argOf(facile.check))
        val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { i, l ->
            if (i != lane) l else l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) })
        }))
        assertTrue(TutoChecks.done(facile, loud, target))
    }
}
