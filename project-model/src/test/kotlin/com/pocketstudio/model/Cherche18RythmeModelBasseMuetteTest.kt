package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideFacts
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.MixTips
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the simple Mix's tip about a bass that is muted. */
class Cherche18RythmeModelBasseMuetteTest {
    /** The assistant's song, its bass 3 dB up, muted or not: the bass tips shown. */
    private fun bassTips(muted: Boolean): List<String> {
        val style = StarterWizard.style("acid_techno")!!
        val p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        assertTrue("a fresh song: no tip", MixTips.of(p).isEmpty())
        val roles = setOf(GuideRoles.BASS, GuideRoles.SUB, GuideRoles.BASS2, GuideRoles.ACID)
        val bass = GuideFacts.of(p).tracks.first { it.role in roles && it.channel != Mixer.MASTER }
        val q = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            if (i == bass.channel) c.copy(volume = GuideLevels.faderOf(GuideLevels.faderDb(c.volume) + 3f), mute = muted) else c
        }))
        return MixTips.of(q).filter { it.ch == bass.channel }.map { it.text }
    }

    @Test
    fun control_aLoudBassClashesWithTheKick() = assertEquals(listOf("La basse et le kick se gênent."), bassTips(false))

    @Test
    fun aMutedBassDoesNotClashWithTheKick() = assertEquals(emptyList<String>(), bassTips(true))
}
