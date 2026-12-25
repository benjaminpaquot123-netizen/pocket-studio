package com.pocketstudio.app.ui

import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Test

/** SEA-80: « Quand je touche Continuer, je reviens sur la piste et la vue où j'étais. » */
class C04ContinueKeepsTabTest {
    private val empty = Project()

    @Test
    fun continueAfterTheHomeScreenKeepsTheTabIWasOn() {
        // On the synth (Synthe), « Accueil », then « Continuer » on the same project: still the synth.
        assertEquals(AppTab.Synthe, continueTab(AppTab.Synthe, leftFor = "p1", projectId = "p1", p = empty))
    }

    @Test
    fun aFreshStartStillOpensAsAStartDoes() {
        assertEquals(OpeningTab.of(empty), continueTab(AppTab.Synthe, leftFor = null, projectId = "p1", p = empty))
        assertEquals(OpeningTab.of(empty), continueTab(AppTab.Synthe, leftFor = "p0", projectId = "p1", p = empty))
    }
}
