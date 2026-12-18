package com.pocketstudio.model.tuto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot TUTO-7, TUTOB-32. Acceptance: quand je choisis un style à 132 BPM, je vois mon projet à 132. Wanted (FAR_TEMPO):
 * the tutorial's project starts away from the style's tempo so its tempo step has something to do; the step names the
 * tempo, and once it is done the project is at the style's tempo (132 for a 132 style), never ticked before.
 */
class Tuto7Tutob32TempoTest {
    @Test
    fun aStyleAt132GivesAProjectAt132OnceTheTempoStepIsDone() {
        var seen132 = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style) ?: continue
            val bpm = target.style.bpm
            val blank = target.blank()
            assertTrue("$style: starts at ${blank.tempoBpm}, too near $bpm", kotlin.math.abs(blank.tempoBpm - bpm) > TutoTarget.TEMPO_SLACK)
            for (level in TutoLevel.entries) {
                var p = blank
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (s.check == "tempo") {
                        assertFalse("$style ${level.code}: tempo ticked before it is set", TutoChecks.done(s, p, target))
                        val set = TutoChecks.show(s, p, target, level) ?: p
                        assertEquals("$style ${level.code}", bpm, set.tempoBpm, 0.0)
                        assertTrue("$style ${level.code}: the style's tempo does not tick it", TutoChecks.done(s, p.copy(tempoBpm = bpm), target))
                        if (bpm == 132.0) seen132++
                    }
                    if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
                }
            }
        }
        assertTrue("no style at 132 BPM with a tempo step", seen132 > 0)
    }
}
