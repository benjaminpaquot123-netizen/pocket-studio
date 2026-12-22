package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-rythme: 3/4 tried, then 4/4 again: a recording that starts late in its bar. */
class Cherche18RythmeModelAllerRetourMesureTest {
    private fun voiceAt(start: Int): Project {
        val p = Project().addAudioTrack("Voix")!!
        val t = p.audioTracks[0]
        return p.copy(audioTracks = listOf(t.copy(clip = AudioClip("voix.wav", "Voix", seconds = 4.0, start = start, loopSteps = 32)))).sanitized()
    }

    private fun startAfterTheRoundTrip(start: Int) =
        voiceAt(start).withBeatsPerBar(3).sanitized().withBeatsPerBar(4).sanitized().audioTracks[0].clip!!.start

    @Test
    fun aVoiceLateInItsBarComesBackWhereItWas() {
        assertEquals(14, voiceAt(14).audioTracks[0].clip!!.start)
        assertEquals(14, startAfterTheRoundTrip(14))
    }

    @Test
    fun control_aVoiceOnTheBarLineOrEarlyInItComesBack() {
        assertEquals(16, startAfterTheRoundTrip(16))
        assertEquals(6, startAfterTheRoundTrip(6))
    }
}
