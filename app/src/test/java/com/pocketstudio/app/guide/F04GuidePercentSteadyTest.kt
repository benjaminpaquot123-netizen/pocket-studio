package com.pocketstudio.app.guide

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * F04 (SEA-19): « … le pourcentage du Guide ne bouge pas tout seul. » While the Guide measures the song by itself,
 * the percent shown stays where it was (no 17 % → 29 % → 22 % under the user's eyes); it moves once the measure is in.
 */
class F04GuidePercentSteadyTest {

    @Test
    fun thePercentHoldsWhileTheGuideMeasures() {
        var held: Int? = null
        fun show(ui: GuideUi): Int = steadyPercent(held, ui).also { held = it }

        assertEquals(17, show(GuideUi(loading = false, percent = 17, total = 30)))
        // The Guide measures by itself: the analyses in between do not move the number.
        assertEquals(17, show(GuideUi(loading = false, percent = 29, total = 30, measuring = true)))
        assertEquals(17, show(GuideUi(loading = false, percent = 22, total = 30, measuring = true)))
        // The measure is in: one move, to the true value.
        assertEquals(22, show(GuideUi(loading = false, percent = 22, total = 30, measured = true)))
        // Nothing held yet (first frame while measuring): the value as it is.
        assertEquals(40, steadyPercent(null, GuideUi(loading = false, percent = 40, total = 30, measuring = true)))
    }
}
