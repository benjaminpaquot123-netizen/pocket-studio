package com.pocketstudio.model.tuto

import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 14, N1 (deep_house ch. 11 step 1, seat lotA/d #202-#213): « monte Envoi réverbe sur la piste Accords ». The
 * Accords' send did not tick, only the snare's did: a "pad" target on the reverb also asked for the snare (the jump
 * up's own step, whose text names both). Acceptance: « L'envoi demandé sur la piste nommée valide l'étape. »
 */
class T14N1SendOnNamedTrackTest {
    private fun steps(style: String) = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }

    private fun upTo(style: String, s: TutoStep): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (x in steps(style)) {
            if (x.id == s.id) return p
            if (x.listening) continue
            var tries = 0
            while (!TutoChecks.done(x, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(x, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, x, p, target)?.first } ?: TutoChecks.show(x, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step")
    }

    private fun sending(p: Project, vararg chs: Int): Project =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i in chs) c.copy(sends = listOf(0.4f) + c.sends.drop(1)) else c }))

    @Test
    fun theAccordsSendAloneTicksWhereTheTextNamesOnlyTheAccords() {
        val style = "deep_house"
        val target = TutoTarget.of(style)!!
        val s = steps(style).first { it.check == "send:0" }
        val p = upTo(style, s)
        val pad = InstrumentTrack.mixerChannel(TutoChecks.trackFor(p, "pad")!!)
        assertFalse("nothing sent yet", TutoChecks.done(s, p, target, null))
        assertTrue("the Accords' send ticks the step", TutoChecks.done(s, sending(p, pad), target, null))
        assertFalse("the snare's alone does not", TutoChecks.done(s, sending(p, Mixer.FIRST_PAD + TutoChecks.laneOf("snare")), target, null))
    }

    @Test
    fun theStylesWhoseTextAlsoNamesTheSnareStillAskForBoth() {
        for (style in listOf("dnb", "dubstep", "jump_up", "jungle", "liquid_dnb", "neurofunk", "riddim")) {
            val target = TutoTarget.of(style)!!
            val s = steps(style).firstOrNull { it.check == "send:0" } ?: continue
            assertTrue(style, "Caisse" in s.text)
            val p = upTo(style, s)
            val pad = InstrumentTrack.mixerChannel(TutoChecks.trackFor(p, "pad")!!)
            val snare = Mixer.FIRST_PAD + TutoChecks.laneOf("snare")
            assertFalse("$style: the chords alone do not tick", TutoChecks.done(s, sending(p, pad), target, null))
            assertTrue("$style: both tick", TutoChecks.done(s, sending(p, pad, snare), target, null))
        }
    }
}
