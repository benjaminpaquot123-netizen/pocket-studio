package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * C18-rythme: the part sheet's intents on songs whose low end is on the pads (the 808, the rumble).
 * Red on purpose; the `control_` tests are green.
 */
class Cherche18RythmeModelEnergie808Test {
    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        val parts = StarterWizard.defaultParts(style).associateWith { part -> StarterWizard.soundsFor(part, style).first() }
        return StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    private fun Project.hits(part: Int, lane: Int) = partView(song[part]).drums.lanes[lane].hits.size
    private fun Project.trackNotes(part: Int, id: Int) = partView(song[part]).track(id).notes.notes.size

    /** Styles whose fullest part with an 808 loses it at level 2, « + basse ». */
    @Test
    fun energyTwoBringsThe808BackIn808Songs() {
        val silent = listOf("trap", "drill", "phonk", "jersey_club", "reggaeton").mapNotNull { id ->
            if (StarterWizard.style(id) == null) return@mapNotNull null
            val p = song(id)
            if (p.padVoices[StudioDrums.LANE_808]?.kind != PadVoice.BASS_808) return@mapNotNull null
            val i = p.song.indices.maxByOrNull { p.hits(it, StudioDrums.LANE_808) }!!
            assertTrue("$id: the 808 plays before", p.hits(i, StudioDrums.LANE_808) > 0)
            id.takeIf { p.withPartEnergy(i, 2).hits(i, StudioDrums.LANE_808) == 0 }
        }
        assertEquals("808 silent at « 2 · + basse »", emptyList<String>(), silent)
    }

    @Test
    fun control_energyTwoKeepsTheBassTrack() {
        val p = song("house")
        val bass = p.bassTrackIds().first()
        val i = p.song.indices.maxByOrNull { p.trackNotes(it, bass) }!!
        assertTrue(p.trackNotes(i, bass) > 0)
        assertTrue("the bass plays at 2", p.withPartEnergy(i, 2).trackNotes(i, bass) > 0)
        assertEquals("and not at 1", 0, p.withPartEnergy(i, 1).trackNotes(i, bass))
    }

    private fun rumbleLane(p: Project) = p.padVoices.entries.first { it.value.kind == PadVoice.RUMBLE }.key

    @Test
    fun aBreakAddedInTechnoHasNoRumble() {
        val p = song("techno")
        val lane = rumbleLane(p)
        val i = p.song.indices.maxByOrNull { p.hits(it, lane) }!!
        assertTrue(p.hits(i, lane) > 0)
        val q = p.breakAfter(i)
        assertEquals("one part more", p.song.size + 1, q.song.size)
        assertEquals("kick", 0, q.hits(i + 1, 0))
        assertEquals("hits of the rumble in the new break", 0, q.hits(i + 1, lane))
    }

    @Test
    fun control_theBreakTheAssistantWritesInTechnoHasNoRumble() {
        val p = song("techno")
        val i = p.song.indices.first { p.sceneLabel(p.song[it].scene).startsWith("Break") }
        assertEquals(0, p.hits(i, 0))
        assertEquals(0, p.hits(i, rumbleLane(p)))
    }
}
