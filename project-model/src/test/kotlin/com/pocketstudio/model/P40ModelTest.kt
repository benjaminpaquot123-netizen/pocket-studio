package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.MixTips
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-40, the model's side: each defect's own sentence, with its witnesses `control…`. */
class P40ModelTest {
    // --- S-n2-1: the drums' loop a part really plays ---

    private val rise = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)).withStepLine(0, 0f, 31, 1f)

    /** Two scenes, drums of [a] and [b] steps, and [song]. */
    private fun song(a: Int, b: Int, vararg song: SongPart): Project {
        val drums = DrumPattern(steps = a).toggle(0, 0)
        return Project(drums = drums, scenes = listOf(Scene("A", drums = drums), Scene("B", drums = DrumPattern(steps = b).toggle(0, 0))), song = song.toList(), automation = listOf(rise))
    }

    private fun lastHeard(p: Project, lane: AutomationLane = rise) = lane.shapeIn(p, null)!!.last

    @Test
    fun aPartOnTheDrumsOfAShorterOneIsDescribedByTheirLoop() =
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, play = mapOf(SongPart.DRUMS to 1)))), 0.03f)

    @Test
    fun aPartOnTheDrumsOfALongerOneIsDescribedByTheirLoop() =
        assertEquals(1f, lastHeard(song(16, 32, SongPart(0, 2, play = mapOf(SongPart.DRUMS to 1)))), 0.03f)

    @Test
    fun aPartShorterThanItsLoopIsDescribedAsFarAsItPlays() {
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, bars = 1))), 0.03f)
        assertEquals("a loop of the curve's own", 0.48f, lastHeard(song(16, 16, SongPart(0, 1, bars = 1)), rise.copy(loopSteps = 32)), 0.03f)
    }

    /** Its second bar alone: the loop carries on where the track was. */
    @Test
    fun controlAPartThatCarriesOnHearsTheEndOfTheLoop() =
        assertEquals(1f, lastHeard(song(32, 16, SongPart(0, 1, from = mapOf(SongPart.DRUMS to 1), bars = 1))), 0.03f)

    @Test
    fun aCurveOfOnePartFollowsTheDrumsItPlays() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(0 to List(128) { if (it < 32) it / 31f else null }))
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, play = mapOf(SongPart.DRUMS to 1))), lane), 0.03f)
        assertEquals("control: its own drums", 1f, lastHeard(song(32, 16, SongPart(0, 1)), lane), 0.03f)
    }

    // --- S-60-3: what sits on « Kick 2 » ---

    private fun saidBass(name: String, style: String? = null): Boolean {
        val base = Project(style = style)
        val drums = DrumPattern().toggle(0, 0).toggle(0, 8).toggle(1, 4).toggle(1, 12)
            .let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 1) l.copy(sample = PadSample("a.wav", name)) else l }) }
        val ch = Mixer.padChannel(1)
        val channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = GuideLevels.faderOf(3f)) else c }
        return MixTips.of(base.copy(drums = drums, mixer = base.mixer.copy(channels = channels))).any { "La basse et le kick" in "$it" }
    }

    @Test
    fun aKickNamed808IsNotTheBass() {
        for (name in listOf("Kick 808", "808 Kick", "kick808", "Grosse caisse 808", "BD 808")) assertFalse(name, saidBass(name))
    }

    @Test
    fun aDrumOnThatPadIsNeverTheBass() {
        for (style in listOf("trap", "drill", "phonk", "jersey_club", "reggaeton")) for (name in listOf("Clap 3", "Grosse caisse", "BD 01", "BD01", "Snare 2", "Charley ouvert", "Hat", "Tom", "Perc 4")) {
            assertFalse("$name in $style", saidBass(name, style))
        }
    }

    @Test
    fun controlAn808OrABassOnThatPadIsTheBass() {
        for (name in listOf("Longue 808", "808", "Sub bass", "Basse ronde")) assertTrue(name, saidBass(name))
        assertTrue(saidBass("Deep one", "trap"))
    }
}
