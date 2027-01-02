package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-55, S-25-3: « Le Refrain devient la première partie : une voix partie un peu en avance reste calée. » */
class P55VoixEnAvanceTest {
    /** Two one-bar parts at 120 BPM; the voice starts [ahead] steps before the second one. */
    private fun song(ahead: Int): Project = Project(
        tempoBpm = 120.0, song = listOf(SongPart(0), SongPart(1)), drums = DrumPattern(steps = 16),
        audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, song = true, start = 16 - ahead))),
    ).let { p -> p.copy(scenes = listOf(Scene(), Scene())) }

    /** Where the « 1 » of the sound's part falls in the sound, in milliseconds from the song's first step. */
    private fun startMs(p: Project): Double = p.audioTracks[0].clip!!.let { it.start * 15_000.0 / p.tempoBpm + it.offsetMs }

    @Test
    fun aVoiceAheadOfThePartNowFirstKeepsItsLead() {
        for (ahead in 1..2) {
            val before = song(ahead)
            val after = before.copy(song = listOf(before.song[1])).followArrangement(before, listOf(1))
            assertEquals("$ahead sixteenths ahead of the part", -ahead * 125.0, startMs(after), 0.01)
        }
    }

    /** Behind another part, nothing changes: the place is a whole step. */
    @Test
    fun control_aVoiceAheadOfALaterPartMovesByWholeSteps() {
        val before = song(2)
        val after = before.copy(song = listOf(before.song[0], before.song[0], before.song[1])).followArrangement(before, listOf(0, 0, 1))
        assertEquals(before.partSteps(before.song[0]) * 2 - 2, after.audioTracks[0].clip!!.start)
        assertEquals(0f, after.audioTracks[0].clip!!.offsetMs)
    }
}
