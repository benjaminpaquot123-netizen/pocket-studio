package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** C18T-73 (C18-rythme-107, 121, 122): what a deleted track leaves behind for the one that takes its place. */
class C18t73TracesTest {
    /** A knob learned on a deleted track's volume does not move the next track added. */
    @Test
    fun aKnobLearnedOnADeletedTrackDoesNotMoveTheNextOne() {
        val one = Project().addTrack("Lead")!!
        val id = one.tracks.single().id
        val ch = InstrumentTrack.mixerChannel(id)
        val learned = one.copy(midiMap = listOf(MidiMapping(20, AutoTarget(AutoTarget.VOLUME, ch)), MidiMapping(21, AutoTarget(AutoTarget.VOLUME, 0))))
        val next = learned.removeTrack(id).addTrack("Nappe")!!
        assertEquals("the new track took the same strip", ch, InstrumentTrack.mixerChannel(next.tracks.single().id))
        assertNotNull("another knob stays", next.midiMap.firstOrNull { it.controller == 21 })
        assertEquals(null, next.midiMap.firstOrNull { it.controller == 20 })
    }

    /** « Tout à zéro » puts a track added by hand at 0 dB, not at the level of the assistant's deleted one. */
    @Test
    fun aNewTrackDoesNotTakeTheDeletedOnesStartVolume() {
        val one = Project().addTrack("Lead")!!
        val id = one.tracks.single().id
        val ch = InstrumentTrack.mixerChannel(id)
        val quiet = one.copy(mixer = one.mixer.copy(channels = one.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = 0.2f) else c }))
        val made = quiet.copy(mixer = quiet.mixer.withStartVolumes())
        assertEquals("the assistant's level comes back", 0.2f, made.mixer.atStartVolumes().channels[ch].volume, 0f)
        val next = made.removeTrack(id).addTrack("Nappe")!!
        assertEquals(Channel().volume, next.mixer.atStartVolumes().channels[ch].volume, 0f)
    }

    /** Muted, on another scene or carrying on in a part: none of it is left to the track in the first one's place. */
    @Test
    fun aTrackInTheFirstOnesPlacePlaysThePartsAsTheyAre() {
        val part = SongPart(0, muted = setOf("inst:0", "drums"), play = mapOf("inst:0" to 1), from = mapOf("inst:0" to 1))
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), song = listOf(part, SongPart(1))).sanitized()
        assertEquals("control: kept by the project", part.play, p.song[0].play)
        val a = p.removeFirstTrack().addTrack("Lead")!!
        val n = a.intoFirstTrack(a.tracks.last().id).sanitized()
        assertEquals(listOf(SongPart(0, muted = setOf("drums")), SongPart(1)), n.song)
    }

    /** The first track's own knob and start volume go with it too; a knob that moves the track shown stays. */
    @Test
    fun theFirstTracksKnobGoesWithIt() {
        val ch = InstrumentTrack.mixerChannel(0)
        val shown = MidiMapping(22, AutoTarget(MidiMapping.SYNTH, ch, 0, 1))
        val p = Project(midiMap = listOf(MidiMapping(20, AutoTarget(AutoTarget.PAN, ch)), shown))
            .let { q -> q.copy(mixer = q.mixer.copy(startVolumes = List(Mixer.CHANNELS) { 0.3f })) }
        val a = p.removeFirstTrack().addTrack("Lead")!!
        val n = a.intoFirstTrack(a.tracks.last().id)
        assertEquals(listOf(shown), n.midiMap)
        assertEquals(Channel().volume, n.mixer.startVolume(ch), 0f)
        assertEquals("another strip's", 0.3f, n.mixer.startVolume(0), 0f)
    }
}
