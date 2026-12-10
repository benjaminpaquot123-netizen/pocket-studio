package com.pocketstudio.app.tuto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Balayage P7, BAL7-04 (deep_house Pro ch.2 hat_do: « fort ou doux, ce sera juste après. »). Acceptance: « la consigne
 * ne parle de nuance que si l'étape la regarde ou si elle l'annonce pour plus tard. » Words that put the nuance off to
 * a later step which checks it are no finding; the rest of the rule stays.
 */
class TutoNuanceBenchRuleTest {
    @Test
    fun nuanceAnnouncedForLaterIsNoFinding() {
        assertNull(TutoSweepNuance.severity("À toi : les charleys sur les cases en pointillé ; fort ou doux, ce sera juste après.", laterVelocity = true))
    }

    @Test
    fun nuanceAskedNowIsStillAFinding() {
        assertEquals("grave", TutoSweepNuance.severity("À toi : les charleys plus doux sur les contretemps.", laterVelocity = false))
        assertEquals("finition", TutoSweepNuance.severity("À toi : les charleys plus doux sur les contretemps.", laterVelocity = true))
        // Put off for later, but no later step checks it: still a finding.
        assertEquals("grave", TutoSweepNuance.severity("À toi : les charleys ; fort ou doux, ce sera juste après.", laterVelocity = false))
        assertNull(TutoSweepNuance.severity("À toi : les charleys sur les cases en pointillé.", laterVelocity = false))
    }
}
