package com.pocketstudio.app.tuto

import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * BenStudio Test v36, CMA-47 (robot: Pro acid techno, chapter 9, the curve step's words hold « Drop » and « Morceau »,
 * not « Par partie »; « Montre-moi » ticks it). Acceptance: dans l'étape des courbes, le tuto parle de parties qui
 * existent et valide quand j'ai dessiné la courbe. The mode the words name is the curve's (F06CurveModeTest, kept).
 */
class V36AcidCurveSongTest {
    @Test
    fun theAcidCurveStepSaysMorceauAndItsSongCurveTicksIt() {
        val style = "acid_techno"
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        val steps = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val filter = steps.first { it.id == "filter" }
        for (s in steps.takeWhile { it !== filter }) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        val text = filter.textPro ?: filter.text
        assertTrue("the step names the Drop: $text", "Drop" in text)
        assertTrue("the step names « Morceau »: $text", "« Morceau »" in text)
        assertFalse("the step no longer names « Par partie »: $text", "Par partie" in text)
        val shown = TutoChecks.show(filter, p, target)
        assertNotNull("« Montre-moi » draws the curve", shown)
        val lane = shown!!.automation.firstOrNull { it !in p.automation }
        assertEquals("the curve shown is a « Morceau » one", AutomationLane.SONG, lane?.mode)
        assertTrue("that curve ticks the step", TutoChecks.done(filter, shown, target))
    }
}
