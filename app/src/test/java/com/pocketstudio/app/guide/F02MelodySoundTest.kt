package com.pocketstudio.app.guide

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.instrumentTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * F02, TUTOA-47 (tour 5, lotB/b, Acid techno, step « guide_open_melody »): « change the melody's sound »
 * opened the riser's sheet (« Souffle montant ») and the chosen sound went on it. In the acid styles the
 * tune is the 303: the guide opens the 303's sound; an effect track (riser, sub drop, texture) never
 * counts as the melody.
 */
class F02MelodySoundTest {
    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }
    private val fx = setOf(StarterWizard.RISER_TRACK, StarterWizard.SUB_DROP_TRACK, StarterWizard.TEXTURE_TRACK)
    private fun go(p: Project) = GuideNav.go(GuideOpen("sounds.main", "song"), p, simple = true)

    @Test
    fun theAcidStylesMelodyIsThe303() {
        for (id in listOf("acid_techno", "acidcore", "acid_house")) {
            assertEquals("$id: the melody's sound is the 303's", GuideGo.AcidSound, go(song(id)))
        }
    }

    @Test
    fun noStyleOpensAnEffectTrackAsTheMelody() {
        for (s in StarterWizard.STYLES) {
            val p = song(s.id)
            val g = go(p)
            if (g !is GuideGo.Sound) continue
            val name = p.instrumentTracks.first { it.id == g.track }.name
            assertFalse("${s.id}: « ${name} » is no melody", (DefaultNames.french(name) ?: name) in fx)
        }
    }
}
