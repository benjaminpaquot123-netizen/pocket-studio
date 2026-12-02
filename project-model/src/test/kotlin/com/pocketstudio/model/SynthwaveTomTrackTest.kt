package com.pocketstudio.model

import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * F060r: the synthwave tutorial says « le pad des toms »; the recipe's tom roll must sit on the Tom pad,
 * so the track the user sees is named « Tom médium », not « Rim ».
 */
class SynthwaveTomTrackTest {
    private val style = StarterWizard.style("synthwave")!!

    @Test fun theTomRollIsOnTheTomPad() {
        val roll = style.lines.single { it.tip.contains("roulement de toms") }
        assertEquals(StarterWizard.Role.Tom, roll.role)
        assertEquals("Tom médium", DefaultNames.KIT_VOICES[roll.role.lane])
    }

    @Test fun noLineSitsOnTheRimPad() {
        assertTrue(style.lines.map { it.role }.toString(), style.lines.none { DefaultNames.KIT_VOICES[it.role.lane] == "Rim" })
    }

    @Test fun theCoupletTheTutorialAsksForPlaysTheExamplesToms() {
        // The example's Couplet (scene 1) keeps the tom roll (a song's Couplet keeps every line but the chorus ones),
        // and the Pré-refrain « keeps the toms »: the tutorial's Couplet asks for them too.
        val plan = StarterWizard.planFor(style, style.lines.map { it.role }.toSet(), StarterWizard.defaultParts(style), acid = false)
        assertTrue(plan.lines.toString(), 1 in plan.lines[StarterWizard.Role.Tom].orEmpty())
        for (level in TutoLevel.entries) {
            val step = TutoCourse.of("synthwave")!!.chaptersFor(level).flatMap { it.steps }.single { it.id == "make_couplet" }
            assertTrue(step.keep, "tom" in step.keep.split(','))
            assertTrue(step.text, "toms" !in step.text)
        }
    }
}
