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

    /**
     * BAL7-01..03: « doux et sans clic » (afro_house kick_do), « descend doucement » (disco lead_do) and « pompe douce »
     * (liquid_dnb bass_do) speak of the sound, not of the strength (Tour10L6VelocityTest's timbre list,
     * Tour9TutoSoftNotesTest): no finding. Another step with the same words still is one.
     */
    @Test
    fun timbreWordsAreNoNuance() {
        assertNull(TutoSweepNuance.severity("À toi : le kick sur les 4 temps, doux et sans clic.", false, "afro_house/kick_do"))
        assertNull(TutoSweepNuance.severity("une ligne qui descend doucement par les notes des accords.", false, "disco/lead_do"))
        assertNull(TutoSweepNuance.severity("crée la piste Basse (« Basse ronde », pompe douce).", false, "liquid_dnb/bass_do"))
        assertEquals("grave", TutoSweepNuance.severity("À toi : le kick sur les 4 temps, doux et sans clic.", false, "techno/kick_do"))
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
