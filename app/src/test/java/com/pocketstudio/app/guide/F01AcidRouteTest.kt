package com.pocketstudio.app.guide

import com.pocketstudio.app.ui.AppTab
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** F01: the tutorial's 303 step opens the 303's screen; « Générer une ligne Acid 303 » writes a line even beside a bass. */
class F01AcidRouteTest {
    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    /** TUTOB-22: « Montre-moi » on the acid step, Mode simple: the 303's screen (where the line is written), not only its sounds. */
    @Test(timeout = 60_000)
    fun tutoAcidStepOpensThe303ScreenInSimpleMode() {
        val p = song("acid_house")
        val want = GuideGo.Tab(AppTab.Acide, listOf("acid_generate"))
        assertEquals(want, GuideNav.tutoGo(GuideOpen("acid", "acid"), p, simple = true))
        assertEquals(want, GuideNav.tutoGo(GuideOpen("acid", "acid"), p, simple = false))
        // The Guide's own « Voir le réglage » keeps its sounds' sheet.
        assertEquals(GuideGo.AcidSound, GuideNav.go(GuideOpen("acid", "acid"), p, simple = true))
    }

    /** SEA-72: a song with a bass track but no 303 line still gets one written by « Générer une ligne Acid 303 ». */
    @Test(timeout = 60_000)
    fun acidLineIsWrittenEvenBesideABassTrack() {
        val house = song("house")
        assertFalse("house has no 303 line", house.allScenes.any { s -> s.acid.steps.take(s.acid.length).any { it.gate } })
        assertTrue(GuideNav.needsAcidLine(house))
        val acid = song("acid_house")
        assertTrue(acid.allScenes.any { s -> s.acid.steps.take(s.acid.length).any { it.gate } })
        assertFalse(GuideNav.needsAcidLine(acid))
    }
}
