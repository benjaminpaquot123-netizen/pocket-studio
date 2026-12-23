package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a frozen track and the kick it ducks under; a burst over a tuned hit. */
class Cherche18RythmeGelRafaleTest {
    /** One part, a kick on the first step, the first track ducking under pad 1 as a new project does. */
    private fun frozen(ducked: Boolean): Project {
        val d = DrumPattern().toggle(0, 0)
        val p = Project(drums = d).syncScenes()
        val bus = MusicBus(members = setOf(InstrumentTrack.mixerChannel(0)), depth = 0.3f, lowDepth = 1f)
        val mixed = if (ducked) p.copy(mixer = p.mixer.copy(sidechainKey = Mixer.padChannel(0), musicBus = bus)) else p
        return Freeze.frozen(mixed.copy(song = listOf(SongPart(0))).sanitized(), 0, "gel.wav", 2.0, "Gel")!!
    }

    private fun Project.withHit(lane: Int, step: Int) = copy(drums = drums.toggle(lane, step)).syncScenes().sanitized()

    @Test
    fun aFrozenTrackIsSaidStaleWhenTheKickItDucksUnderMoved() {
        assertTrue("the kick it ducks under changed", Freeze.isStale(frozen(true).withHit(0, 6), 0))
    }

    @Test
    fun aFrozenTrackIsSaidStaleWhenTheDuckingChanged() {
        val f = frozen(true)
        val softer = f.copy(mixer = f.mixer.copy(musicBus = f.mixer.musicBus!!.copy(depth = 0f, lowDepth = 0f))).sanitized()
        assertTrue("the ducking changed", Freeze.isStale(softer, 0))
    }

    @Test
    fun control_aFrozenTrackThatDoesNotDuckStaysUpToDate() {
        assertFalse("no ducking, the kick changes nothing", Freeze.isStale(frozen(false).withHit(0, 6), 0))
        assertFalse("another pad changes nothing", Freeze.isStale(frozen(true).withHit(2, 6), 0))
        assertTrue("another tempo", Freeze.isStale(frozen(true).let { it.copy(tempoBpm = it.tempoBpm + 10) }, 0))
    }

    private fun burst() = DrumPattern().toggle(0, 0).withHitDetail(0, 0, pan = -0.5f, pitch = 5).burst(0, 0).lanes[0].hits

    @Test
    fun aBurstKeepsTheNoteOfTheHitHeld() = assertEquals(listOf(5, 5, 5, 5), (0..3).map { burst().getValue(it).pitch })

    @Test
    fun aBurstKeepsThePlaceOfTheHitHeld() = assertEquals(listOf(-0.5f, -0.5f, -0.5f, -0.5f), (0..3).map { burst().getValue(it).pan })

    @Test
    fun control_aRollOnOneHitKeepsItsNote() =
        assertEquals(5, DrumPattern().toggle(0, 0).withHitDetail(0, 0, pan = -0.5f, pitch = 5).withRoll(0, 0, 4, 1).lanes[0].hits.getValue(0).pitch)
}
