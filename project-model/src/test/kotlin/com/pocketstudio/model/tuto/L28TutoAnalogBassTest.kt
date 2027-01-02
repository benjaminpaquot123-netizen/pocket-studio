package com.pocketstudio.model.tuto

import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.track
import com.pocketstudio.model.guide.GuideSheets
import com.pocketstudio.model.i18n.I18n
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28-TUTO-1, SONS-30 (tour 6, seat B/b#78: the tuto announced a track with the sound « Basse analogique »; the
 * track made was named « Bass Plaits », with the knobs of a drum model). « Quand le tuto annonce une piste « basse
 * analogique », la piste porte ce son et des réglages de basse. »
 */
class L28TutoAnalogBassTest {
    @Test
    fun theBassTrackOfAStepNamingAnalogBassCarriesThatSound() {
        I18n.lang = com.pocketstudio.model.i18n.Lang.FR
        val analog = SoundLibrary.PLAITS.single { it.name == "Basse analogique" }.sound
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val course = TutoCourse.of(style)!!
            val steps = course.chapters.flatMap { it.steps }
                .filter { s -> s.target == "bass" && listOfNotNull(s.text, s.textPro).any { "Basse analogique" in it } }
            if (steps.isEmpty()) continue
            val target = TutoTarget.of(style)!!
            val (p, id) = TutoChecks.partTrack(target.blank(), "bass", target) ?: run { failed += "$style: no bass track"; continue }
            val t = p.track(id)
            checked++
            val name = GuideSheets.tabSoundName(t)
            if (name != "Basse analogique") failed += "$style: the track's sound is « $name » (engine ${t.engine}, model ${t.plaits.model})"
            if (t.engine == 1 && t.plaits.model != analog.model) failed += "$style: model ${t.plaits.model}, not the analog's ${analog.model}"
        }
        assertTrue("no step names « Basse analogique »", checked >= 2)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }
}
