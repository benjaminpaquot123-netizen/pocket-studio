package com.pocketstudio.app.remix

import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * F20-B, CMA-04 (grave): « Fin ici » with the orange line on « Début » (where the screen opens it)
 * moved the whole piece: « Début » jumped and « Écouter le bout » kept its old length. Only « Fin »
 * moves, and the length the card announces changes with it.
 */
class CutF20bSpanEndTest {
    private val frames = 30L * BOARD_RATE
    private val beat = 24_000L  // 120 BPM
    private val phrases = listOf(48_000L until 144_000L, 168_000L until 264_000L)

    private fun model() = CutModel("song", frames, 120.0, 0.0, SongCuts("song"), onChange = {})

    @Test
    fun endHereWithTheLineOnStartMovesOnlyTheEnd() {
        val m = model()
        m.firstCuts(AutoCut.Phrases, 0, frames, phrases)
        val first = m.span!!
        m.cursor = first.start  // where the screen puts the orange line on arrival
        assertTrue(m.setEnd())
        val now = m.span!!
        assertEquals("« Début » stays", first.start, now.start)
        assertNotEquals("the length changes", first.frames, now.frames)
        assertEquals("one beat long at least", first.start + beat, now.end)
        assertNotEquals(spanLength(m, first.frames), spanLength(m, now.frames))
    }

    @Test
    fun endHereBeforeStartNeverMovesTheStart() {
        val m = model()
        m.firstCuts(AutoCut.Phrases, 0, frames, phrases)
        val first = m.span!!
        m.cursor = first.start - 2 * beat
        assertTrue(m.setEnd())
        assertEquals(first.start, m.span!!.start)
        assertEquals(first.start + beat, m.span!!.end)
    }
}
