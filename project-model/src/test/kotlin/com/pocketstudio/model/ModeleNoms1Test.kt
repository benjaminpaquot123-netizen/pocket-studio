package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot MODELE-NOMS-1: DIALOG-24, DIALOG-25 (the analysis), CMA-62 (the model's side). */
class ModeleNoms1Test {
    @After
    fun reset() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    /** DIALOG-24: « Quand je passe de Simple à Pro, chaque piste garde le même nom. » */
    @Test
    fun aTrackKeepsItsNameFromSimpleToPro() {
        val names = listOf("Lead", "Sub", "Stabs", "Pluck", "Sub drop", "Lead 2", StarterWizard.SUB_TRACK, StarterWizard.SUB_DROP_TRACK)
        for (lang in listOf(Lang.FR, Lang.EN, Lang.DE)) {
            I18n.lang = lang
            names.forEach { name ->
                I18n.everyday = false
                val pro = DefaultNames.shown(name)
                I18n.everyday = true
                assertEquals("$lang « $name »", pro, DefaultNames.shown(name))
            }
        }
    }

    /** DIALOG-25: « Quand je passe d'un mode à l'autre, la progression du même projet affiche le même pourcentage. » */
    @Test
    fun theSameSongShowsTheSamePercentInBothModes() {
        val style = StarterWizard.style("jump_up")!!
        val p = GuideActions.withBaseline(
            StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
                StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }),
        )
        val pro = GuideAnalyzer.analyze(p, simple = false)
        val simple = GuideAnalyzer.analyze(p, simple = true)
        assertTrue("some cards settled: ${pro.percent} %", pro.percent > 0)
        assertEquals(pro.percent, simple.percent)
    }

    /** CMA-62: « La courbe de la partie Break montre ses 8 mesures. » 8 bars of 16 steps are kept. */
    @Test
    fun aCurveKeepsItsEightBars() {
        assertTrue("${AutomationLane.STEPS}", AutomationLane.STEPS >= 128)
        val values = List(128) { i -> if (i == 120) 0.5f else null }
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), values = values, loopSteps = 128).sanitized()
        assertEquals(128, lane.loopSteps)
        assertEquals(0.5f, lane.values[120])
    }
}
