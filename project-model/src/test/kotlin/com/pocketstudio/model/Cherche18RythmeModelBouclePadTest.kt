package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: a pad with its own loop, then a shorter drum loop. Red on the frozen code. */
class Cherche18RythmeModelBouclePadTest {
    /** The steps of pad 0 the engine still plays: its own loop, else the pattern's. */
    private fun heard(d: DrumPattern): Set<Int> = d.lanes[0].hits.keys.filter { it < d.lanes[0].loopSteps(d.steps) }.toSet()

    /** Every hit still heard has a cell in the grid, or at least a touch that takes it away. */
    private fun everyHeardHitCanGo(d: DrumPattern) {
        val left = heard(d).fold(d) { p, step -> p.setHit(0, step, false) }
        assertEquals("heard on a grid of ${d.steps} cells, and no way to take it away", emptySet<Int>(), heard(left))
    }

    private fun ownLoop(length: Int): DrumPattern = DrumPattern(steps = 32).toggle(0, 20).withLaneLength(0, length)

    @Test
    fun aHitHeardAfterTheLoopIsShortenedCanBeTakenAway() = everyHeardHitCanGo(ownLoop(24).withSteps(16))

    @Test
    fun aHitHeardAfterTheSignatureChangeCanBeTakenAway() {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 13).withLaneLength(0, 14))
        everyHeardHitCanGo(p.withBeatsPerBar(3).drums)
    }

    @Test
    fun control_withoutItsOwnLoopTheHitIsSilent() {
        assertTrue(heard(ownLoop(0)).isNotEmpty())
        everyHeardHitCanGo(ownLoop(0).withSteps(16))
    }

    @Test
    fun control_beforeTheLoopIsShortenedTheHitCanGo() = everyHeardHitCanGo(ownLoop(24))
}
