package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-71, one pad at a time: « ⇠ » and « ⇢ », « Remplir », the 32nd burst (C18-rythme-2, 9, 11, 460). */
class C18t71PadsTest {
    private fun pad(vararg at: Int, length: Int = 0, steps: Int = 16) = DrumPattern(steps = steps).let { d ->
        d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 2) l.copy(hits = at.associateWith { Hit() }, length = length) else l })
    }

    private fun DrumPattern.at() = lanes[2].hits.keys.toSortedSet().toList()

    // --- C18-rythme-2

    @Test
    fun shiftingAPadWithItsOwnLoopKeepsEveryHitHeard() {
        assertEquals("« ⇠ »", listOf(2, 5, 8, 11), pad(0, 3, 6, 9, length = 12).rotate(2, -1).at())
        assertEquals("« ⇢ »", listOf(0, 3, 6, 9), pad(2, 5, 8, 11, length = 12).rotate(2, 1).at())
    }

    @Test
    fun aHitPastThePadsOwnLoopStaysPut() = assertEquals(listOf(1, 14), pad(0, 14, length = 12).rotate(2, 1).at())

    @Test
    fun control_aPadWithoutItsOwnLoopTurnsOverThePattern() = assertEquals(listOf(4, 15), pad(0, 5).rotate(2, -1).at())

    // --- C18-rythme-9

    @Test
    fun aTripletShiftedStaysInsideTheLoop() {
        val d = pad(0, 4, 14).withSpread(2, 14, 3, 2)
        val once = d.rotate(2, 1)
        assertTrue("past the loop: ${once.lanes[2].hits}", once.lanes[2].hits.none { (step, hit) -> step + hit.span > 16 })
        assertEquals("nothing lost, the rhythm as it was", listOf(0, 2, 6), once.at())
        assertEquals("still a triplet", 2, once.lanes[2].hits.getValue(0).span)
        assertEquals("and back", d, once.rotate(2, -1))
    }

    @Test
    fun control_aTripletInTheMiddleMovesByOneStep() = assertEquals(listOf(1, 5), pad(0, 4).withSpread(2, 4, 3, 2).rotate(2, 1).at())

    // --- C18-rythme-11

    /** Two bars, down to one, the hats filled, back to two: the hats play in the second bar too. */
    @Test
    fun aPadFilledOnAShortLoopPlaysWhenItGrowsAgain() {
        val two = DrumPattern(steps = 32).fill(0, 4).fill(2, 4)
        val back = two.withSteps(16).fill(2, 2).withSteps(32)
        assertEquals("hats of bar 1", (0 until 16 step 2).toList(), back.at().filter { it < 16 })
        assertTrue("hats of bar 2: ${back.at()}", back.at().any { it >= 16 })
        assertEquals("the kick's bar 2", two.lanes[0], back.lanes[0])
    }

    @Test
    fun aPadFilledForTheFirstTimeOnAShortLoopPlaysInTheBarsThatComeBack() {
        val back = DrumPattern(steps = 32).fill(0, 4).withSteps(16).fill(2, 2).withSteps(32)
        assertEquals((0 until 32 step 2).toList(), back.at())
    }

    @Test
    fun control_aFillWithNoBarKeptWritesTheLoopAlone() =
        assertEquals((0 until 16 step 4).toList(), pad(1, 2, 3).fill(2, 4).at())

    // --- C18-rythme-460

    private fun burst() = DrumPattern().toggle(0, 0, 0.6f).withHitDetail(0, 0, pan = -0.5f, pitch = 5).burst(0, 0).lanes[0].hits

    @Test
    fun aBurstKeepsTheNoteOfTheHitHeld() {
        assertEquals(listOf(5, 5, 5, 5), (0..3).map { burst().getValue(it).pitch })
        assertEquals(List(4) { -0.5f }, (0..3).map { burst().getValue(it).pan })
        assertEquals(List(4) { 0.6f }, (0..3).map { burst().getValue(it).velocity })
    }

    /** The timing of the hit held goes with it too (« en avance », « en retard »). */
    @Test
    fun aBurstKeepsTheTimingOfTheHitHeld() {
        val d = DrumPattern().toggle(0, 0).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(0 to Hit(offset = 7f))) else l }) }
        assertEquals(List(4) { 7f }, (0..3).map { d.burst(0, 0).lanes[0].hits.getValue(it).offset })
    }

    @Test
    fun aBurstLeavesTheOtherHitsTheirOwnNote() {
        val d = DrumPattern().toggle(0, 0).withHitDetail(0, 0, 0f, 5).toggle(0, 2).withHitDetail(0, 2, 0f, -3).burst(0, 0)
        assertEquals(listOf(5, 5, -3, 5), (0..3).map { d.lanes[0].hits.getValue(it).pitch })
    }

    @Test
    fun control_aRollOnOneHitKeepsItsNote() =
        assertEquals(5, DrumPattern().toggle(0, 0).withHitDetail(0, 0, pan = -0.5f, pitch = 5).withRoll(0, 0, 4, 1).lanes[0].hits.getValue(0).pitch)
}
