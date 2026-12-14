package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 14, N32 (phonk Pro, step « fill », seat lotB/a #113-#118): the card asks « Roulement » ×4 « ↗ Montant »; the roll
 * ×4 alone ticked the step before « ↗ Montant » was chosen. Acceptance: « L'étape du roll attend le sens demandé. »
 */
class T14N32RisingRollTest {
    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    @Test
    fun theRollMustRiseWhenTheCardSaysSo() {
        for (style in listOf("phonk", "trap")) {
            val target = TutoTarget.of(style)!!
            val step = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.check == "fill" && "Montant" in it.textFor(TutoLevel.Pro) }
            val before = upTo(style, step.id)
            val shown = TutoChecks.show(step, before, target, TutoLevel.Pro)
            assertNotNull("$style: a roll to show", shown)
            shown!!
            assertTrue("$style: the roll shown ticks the step", TutoChecks.done(step, shown, target, null))
            // The same roll ×4, left even (« ↗ Montant » not chosen).
            fun flat(d: com.pocketstudio.model.DrumPattern) = d.copy(lanes = d.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(ramp = 0) }) })
            val even = shown.copy(drums = flat(shown.drums), scenes = shown.scenes.map { s -> s.copy(drums = flat(s.drums)) })
            assertEquals("$style: still a roll ×4", true, (listOf(even.drums) + even.scenes.map { it.drums }).any { d -> d.lanes.any { l -> l.hits.values.any { it.repeats >= 4 } } })
            assertFalse("$style: an even roll does not tick « ↗ Montant »", TutoChecks.done(step, even, target, null))
        }
    }
}
