package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a new empty part in 3/4 and 5/4, and a track added to the assistant's song under the kick. */
class Cherche18RythmeModelValseTest {
    /** One bar of the metre with a kick, then a new empty part. */
    private fun newPart(beats: Int): Project {
        val first = Project().sanitized().withBeatsPerBar(beats)
        assertEquals("control: the first part is one bar", first.stepsPerBar, first.sceneSteps(0))
        return first.copy(drums = first.drums.withHit(0, 0)).switchScene(1)
    }

    private fun DrumPattern.withHit(lane: Int, step: Int) =
        copy(lanes = lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = l.hits + (step to Hit())) else l })

    @Test
    fun control_aNewEmptyPartInFourFourIsOneBar() {
        val p = newPart(4)
        assertEquals(16, p.drums.steps)
        assertEquals(16, p.sceneSteps(1))
    }

    @Test
    fun aNewEmptyPartInThreeFourIsOneBar() {
        val p = newPart(3)
        assertEquals("the drums' loop", 12, p.drums.steps)
        assertEquals("the part", 12, p.sceneSteps(1))
    }

    @Test
    fun aNewEmptyPartInFiveFourIsOneBar() {
        val p = newPart(5)
        assertEquals("the drums' loop", 20, p.drums.steps)
        assertEquals("the part", 20, p.sceneSteps(1))
    }

    // The assistant's song ducks its melodic tracks under the kick.

    private fun made(): Project {
        val style = StarterWizard.style("retro_techno")!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, StarterWizard.Mood.Dark,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    private fun Project.ducked(id: Int) = InstrumentTrack.mixerChannel(id) in mixer.musicBus!!.members

    @Test
    fun aDuplicatedTrackOfTheAssistantsSongStillDucksUnderTheKick() {
        val p = made()
        val source = p.tracks.first { p.ducked(it.id) }
        val q = p.duplicateTrack(source.id)!!
        val copy = q.tracks.first { t -> p.tracks.none { it.id == t.id } }
        assertTrue("control: the first one ducks", q.ducked(source.id))
        assertTrue("« ${copy.name} », the copy of « ${source.name} », ducks", q.ducked(copy.id))
    }

    @Test
    fun aTrackAddedToTheAssistantsSongDucksUnderTheKick() {
        val p = made()
        val q = NewTracks.add(p, TrackKind.Melody, null, write = true)!!
        val added = q.tracks.first { t -> p.tracks.none { it.id == t.id } }
        assertTrue("« ${added.name} » ducks", q.ducked(added.id))
    }

    /** The sub drop stays out, copied or not. */
    @Test
    fun control_aSubDropStaysOut() {
        val p = made().let { it.addTrack(StarterWizard.SUB_DROP_TRACK)!! }
        val drop = p.tracks.first { it.name == StarterWizard.SUB_DROP_TRACK }
        assertFalse(p.ducked(drop.id))
    }
}
