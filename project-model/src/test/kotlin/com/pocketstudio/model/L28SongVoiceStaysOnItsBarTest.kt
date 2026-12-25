package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Lot L28, REV-95: a voice placed on the song (a song clip) must stay on its bar when a part is inserted before it.
 * Acceptance: « À l'insertion, la voix du morceau reste sur sa mesure. »
 */
class L28SongVoiceStaysOnItsBarTest {
    @Test
    fun aPartInsertedBeforeTheVoicePushesItWithItsBar() {
        val base = Project().sanitized().copySceneTo(1)
        val bar = base.stepsPerBar
        val song = listOf(SongPart(0, 1, bars = 4), SongPart(1, 1, bars = 4))
        // The voice starts one bar into the second part (bar 5 of the song).
        val voice = AudioClip("voix.wav", "Voix", seconds = 4.0, start = 5 * bar, song = true)
        val p = base.copy(song = song, audioTracks = listOf(AudioTrack(0, "Voix", clip = voice)))
        val q = p.insertSongPart(1, 0)
        val added = q.partSteps(q.song[1])
        assertEquals("still one bar into the part it sang over", 5 * bar + added, q.audioTracks[0].clip!!.start)
        // Inserted after it: the voice does not move.
        assertEquals(5 * bar, p.insertSongPart(2, 0).audioTracks[0].clip!!.start)
    }
}
