package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a part cut in two (a fill, « Couper la partie ») and the tracks that must carry on over the cut. */
class Cherche18RythmeModelFillPriseTest {
    private val voice = SongPart.audio(0)

    /** One bar of drums at 120, its part eight times. */
    private fun song(repeats: Int = 8) = Project(tempoBpm = 120.0, song = listOf(SongPart(0, repeats = repeats))).sanitized()

    /** A take of the scene, « une fois par partie », on audio track 0. */
    private fun Project.withVoice(seconds: Double): Project {
        val p = if (audioTracks.isEmpty()) addAudioTrack()!! else this
        return p.copy(audioTracks = p.audioTracks.map { it.copy(clip = AudioClip("v.wav", "Prise", seconds = seconds, scene = 0, once = true)) })
    }

    // The fill, then the track.

    @Test
    fun control_aVoiceThereBeforeTheFillCarriesOn() {
        val p = song().withVoice(4.0).fillAtEnd(0)
        assertEquals(2, p.song.size)
        assertEquals(7, p.song[1].fromBars(voice))
    }

    @Test
    fun aVoiceTrackAddedAfterTheFillCarriesOnOverIt() {
        val p = song().fillAtEnd(0).withVoice(4.0)
        assertEquals(2, p.song.size)
        assertTrue("control: heard over the fill", p.audioPlays(0, p.song[1]))
        assertEquals("the voice's place at the fill", 7, p.song[1].fromBars(voice))
    }

    @Test
    fun aTakeRecordedAfterTheFillCarriesOnOverIt() {
        val p = song().fillAtEnd(0).withTake(PendingTake(track = 0, file = "v.wav", name = "Prise", seconds = 4.0, bpm = 120.0))
        assertNotNull(p.audioTracks.firstOrNull()?.clip)
        assertEquals("the voice's place at the fill", 7, p.song[1].fromBars(voice))
    }

    @Test
    fun aMelodyTrackAddedAfterTheFillCarriesOnOverIt() {
        val before = song().addTrack()!!
        val id = before.tracks.last().id
        assertEquals("control: there before", 7, before.fillAtEnd(0).song[1].fromBars(SongPart.inst(id)))
        val p = song().fillAtEnd(0).addTrack()!!
        assertEquals("the melody's place at the fill", 7, p.song[1].fromBars(SongPart.inst(p.tracks.last().id)))
    }

    // « Couper la partie ».

    @Test
    fun control_aPartWithItsOwnLengthCarriesOnWhenCut() {
        val p = song().withVoice(4.0).let { it.copy(song = listOf(SongPart(0, bars = 4))) }.splitSongPart(0, 2)
        assertEquals(2, p.song[1].fromBars(voice))
    }

    @Test
    fun aRepeatedPartCutInTwoDoesNotSingAgain() {
        val p = song(4).withVoice(4.0).splitSongPart(0, 2)
        assertTrue("control: heard after the cut", p.audioPlays(0, p.song[1]))
        assertEquals(listOf(2, 2), p.song.map { it.repeats })
        assertEquals("the voice's place at the cut", 2, p.song[1].fromBars(voice))
    }

    // The drawing.

    @Test
    fun theVoiceIsNotDrawnAgainWhereItCarriesOn() {
        val p = song().withVoice(2.0).fillAtEnd(0)
        val spans = p.audioSpans(0)
        assertEquals("control: drawn in its part", 1, spans[0].size)
        assertEquals("the take ended long before the fill", 7, p.song[1].fromBars(voice))
        assertEquals("drawn over the fill", emptyList<ClosedFloatingPointRange<Float>>(), spans[1])
    }
}
