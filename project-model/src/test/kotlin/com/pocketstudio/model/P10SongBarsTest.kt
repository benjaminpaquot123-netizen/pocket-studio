package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, S-91-7: a passage chosen in bars of three starts at the bar asked (the song counts bars of four). */
class P10SongBarsTest {
    @Test
    fun inThreeFourThePassageStartsAtTheBarAsked() {
        val asked = SongImport(takeTempo = false, setKey = false, place = SongPlace.Passage, fromBar = 8, bars = 4)
        val song = asked.inSongBars(3)
        assertEquals(8 * 3, song.fromBar * 4)
        assertEquals(4 * 3, song.bars * 4)
        assertEquals(asked, asked.inSongBars(4))
    }
}
