package com.pocketstudio.app.session

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * F04 (SEA-52): « Quand le téléphone est déplié, la Timeline prend la place gagnée : plus de morceau ou des pistes
 * plus hautes, sans transport en double ni bande vide. »
 */
class F04TimelineUnfoldedTest {

    @Test
    fun anUnfoldedPhoneFillsItsHeightWithTallerRows() {
        // An unfolded phone: about 700 dp for four tracks and a curve. On a folded phone the rows stop at ROW_MAX
        // (an empty band under them); unfolded, they take the room.
        val available = 700.dp
        val rowH = timelineRowHeight(available, 4, 1, tall = false, roomy = true)
        assertEquals((available - LANE_H) / 4, rowH)
        assertTrue(rowH > ROW_MAX)
        // Never giant: one track keeps the tall bound.
        assertEquals(ROW_TALL_MAX, timelineRowHeight(available, 1, 0, tall = false, roomy = true))
        // The folded phone is unchanged.
        assertEquals(ROW_MAX, timelineRowHeight(available, 2, 0, tall = false))
    }

    @Test
    fun anUnfoldedPhoneShowsMoreOfALongSong() {
        // 64 bars on an unfolded grid of 650 dp: about 10 dp a bar shows the whole song, not 20 dp (half cut).
        val wide = timelineStartBar(650.dp, 64, roomy = true)
        assertTrue("whole song on screen: $wide", wide * 64 <= 650.dp - 16.dp + 0.5.dp)
        // A folded phone keeps 20 dp a bar for a long song (readable clips).
        assertEquals(20.dp, timelineStartBar(260.dp, 64, roomy = false))
        // A short song still fits at a readable size, capped.
        assertEquals(48.dp, timelineStartBar(650.dp, 4, roomy = true))
    }
}
