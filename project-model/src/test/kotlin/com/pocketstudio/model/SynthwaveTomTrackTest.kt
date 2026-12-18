package com.pocketstudio.model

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
}
