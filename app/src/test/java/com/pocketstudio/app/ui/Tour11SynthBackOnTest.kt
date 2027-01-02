package com.pocketstudio.app.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, F131-cov: « Le retour arrière est couvert : AppRoot passe
 * `backOn = !showTimeline && !guideOpen && guideSpot == null && !helpLabels`, avec son test. »
 */
class Tour11SynthBackOnTest {
    @Test
    fun notesTakeBackOnlyWhenNothingLiesOverThem() {
        assertTrue(synthBackOn(showTimeline = false, guideOpen = false, guideSpot = null, helpLabels = false))
        assertFalse(synthBackOn(showTimeline = true, guideOpen = false, guideSpot = null, helpLabels = false))
        assertFalse(synthBackOn(showTimeline = false, guideOpen = true, guideSpot = null, helpLabels = false))
        assertFalse(synthBackOn(showTimeline = false, guideOpen = false, guideSpot = listOf("synth_notes"), helpLabels = false))
        assertFalse(synthBackOn(showTimeline = false, guideOpen = false, guideSpot = null, helpLabels = true))
    }
}
