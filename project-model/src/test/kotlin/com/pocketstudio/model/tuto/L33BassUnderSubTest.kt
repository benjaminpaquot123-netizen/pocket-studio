package com.pocketstudio.model.tuto

import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L33, REV-198 / LOT-D-2: the tuto's Sub played under a full Basse, both in the lows (the assistant cuts the bass's
 * lows, the tuto did not). Acceptance: dans le tuto, la basse ne déborde pas au-dessus de la Sub : « Copier la basse
 * une octave plus bas » met aussi un coupe-bas (vers 100 Hz) sur la piste Basse, pas un filtre que l'étape de courbe
 * balaierait, et laisse une place pour la Pompe.
 */
class L33BassUnderSubTest {
    @Test
    fun theSubStepCutsTheBassLows() {
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val steps = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
            val sub = steps.firstOrNull { it.check == "track:sub" } ?: continue
            val target = TutoTarget.of(style)!!
            // The course up to its Sub step, as the user meets it (earlier steps done by their buttons).
            val bare = TutoChecks.withEarlier(sub, target.blank(), target)
            val bass = TutoChecks.trackFor(bare, "bass") ?: continue
            val ch = InstrumentTrack.mixerChannel(bass)
            val shown = TutoChecks.show(sub, bare, target) ?: continue
            seen++
            val strip = shown.mixer.channels[ch].inserts
            val eq = strip.singleOrNull { it.effect == EffectType.PARAM_EQ }
            assertTrue("$style: no low cut on the Basse under the Sub", eq != null && eq.params[3] >= 0.4f)
            assertEquals("$style: the EQ's bell moved", 0.5f, eq!!.params[1], 1e-4f)
            assertEquals("$style: a filter added (the curve step would sweep it)",
                bare.mixer.channels[ch].inserts.count { it.effect == EffectType.FILTER }, strip.count { it.effect == EffectType.FILTER })
            assertTrue("$style: no room left for the Pompe", strip.any { it.effect == EffectType.NONE })
            assertTrue("$style: the Sub step no longer ticks", TutoChecks.done(sub, shown, target))
        }
        assertTrue("courses with a Sub: $seen", seen >= 5)
    }
}
