package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-remix-208: only the stems heard say where the song ends. */
class C18t03PisteMuetteTest {
    /** 8 bars at 120 BPM (16 s), a song of 64 s; the voice (stem [VOICE]) cut where the arrangement ends. */
    private fun voiceCutAtTheEnd(others: StemMix, voice: StemMix = StemMix()) = Project(
        song = listOf(SongPart(0, bars = 8)),
        remix = Remix(
            setId = "s", name = "Song", songBpm = 120.0, seconds = 64.0, placed = true,
            stems = List(Remix.STEMS) { if (it == VOICE) voice.copy(clips = listOf(StemClip(at = 0.0, from = 0.0, length = 16.0))) else others },
        ),
    )

    @Test
    fun theStemsSwitchedOffDoNotMakeTheSongTooLong() {
        val p = voiceCutAtTheEnd(StemMix(mute = true))
        assertEquals("the voice, alone heard, ends with the arrangement", 0, p.remixOverrunSeconds())
        assertEquals(8, p.remixEndBars())
    }

    /** Control: the other stems heard, the song does run 48 s past the arrangement. */
    @Test
    fun control_theStemsHeardAreCounted() {
        assertEquals(48, voiceCutAtTheEnd(StemMix()).remixOverrunSeconds())
    }

    /** Control: every stem cut there, nothing runs over. */
    @Test
    fun control_everyStemCutThereSaysNothing() {
        val cut = StemMix(clips = listOf(StemClip(at = 0.0, from = 0.0, length = 16.0)))
        assertEquals(0, voiceCutAtTheEnd(cut).remixOverrunSeconds())
    }

    private companion object { const val VOICE = 3 }
}
