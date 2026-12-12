package com.pocketstudio.model

import org.junit.Assert.assertTrue
import org.junit.Test

/** EPA-03: the 303 of a fresh acid techno song is heard in its first 40 seconds, the kick under it. */
class AcidTechnoIntroTest {
    private fun firstAcidBar(id: String): Pair<Int, SongShape.Shape> {
        val s = StarterWizard.style(id)!!
        val plan = StarterWizard.planFor(s, s.lines.map { it.role }.toSet(), StarterWizard.defaultParts(s), acid = true)
        val shape = SongShape.shape(s, plan)
        var bar = 0
        for (b in shape.blocks) {
            if (shape.scenes[b.scene].content.acid) return bar to shape
            bar += b.bars
        }
        return Int.MAX_VALUE to shape
    }

    @Test
    fun theAcidTechno303ComesInDuringTheSecondHalfOfItsIntro() {
        val s = StarterWizard.style("acid_techno")!!
        val (bar, shape) = firstAcidBar("acid_techno")
        val seconds = bar * 4 * 60.0 / s.bpm
        // At least 12 seconds of 303 inside the first 40 (Moteur seul plays 40 s), never from the very first bar.
        assertTrue("303 first heard at bar $bar ($seconds s)", bar in 8..16 && seconds <= 28.0)
        // The kick plays wherever the 303 plays in the intro: the line never stands alone on top of the beat.
        for (b in shape.blocks.takeWhile { it.sec == SongShape.Sec.Intro }) {
            val c = shape.scenes[b.scene].content
            if (c.acid) assertTrue("intro block with the 303 but no kick", StarterWizard.Role.Kick in c.lines)
        }
    }

    @Test
    fun theOtherAcidStylesKeepTheir303AfterTheIntro() {
        // acid_house keeps its Intro without the 303 (WizardAcidTest, TechnoStylesTest pin its plan).
        val s = StarterWizard.style("acid_house")!!
        val plan = StarterWizard.planFor(s, s.lines.map { it.role }.toSet(), StarterWizard.defaultParts(s), acid = true)
        assertTrue(0 !in plan.acid)
    }
}
