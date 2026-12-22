package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: a row's ▶ keeps the rules of its pads (« un seul à la fois », « Tenir »). */
class Cherche18LiveRangeeModelTest {
    private val loop = LiveClip("c.wav", "Boucle", 4)

    private fun started(vararg clips: LiveClip): List<Int> {
        val pads = clips.foldIndexed(LivePads()) { i, p, c -> p.with(i, c) }
        return PadLive.rowLaunch(pads, 0, emptySet(), emptySet()).starting
    }

    /** « Les pads d'un même groupe se coupent entre eux »: two of them never start together. */
    @Test
    fun aRowStartsOnePadOfAGroup() {
        val on = started(PadLive.withGroup(loop, 1), PadLive.withGroup(loop, 1), loop)
        assertEquals("pads of the group started: $on", 1, on.count { it < 2 })
    }

    /** « Tenir : il joue tant que j'appuie »: no finger on it, it does not start. */
    @Test
    fun aRowDoesNotStartAHeldPad() = assertEquals(listOf(0), started(loop, PadLive.withMode(loop, PadMode.HOLD)))
}
