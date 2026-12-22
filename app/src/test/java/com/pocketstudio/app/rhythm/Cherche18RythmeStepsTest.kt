package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CHERCHE-18, zone « rythme »: the steps of a pad, the cuts of a sound and its name. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeStepsTest {
    private fun drums() = Project().drums.let { d -> d.copy(steps = 16, lanes = d.lanes.map { it.copy(hits = emptyMap(), length = 0) }) }

    private fun String.hasHalfLetter() = indices.any { i ->
        (this[i].isHighSurrogate() && getOrNull(i + 1)?.isLowSurrogate() != true) || (this[i].isLowSurrogate() && getOrNull(i - 1)?.isHighSurrogate() != true)
    }

    /** A triplet on the last two steps, « ⇢ » once: it may not ring past the end of the loop into its first step. */
    @Test
    fun aTripletShiftedStaysInsideTheLoop() {
        val d = drums().toggle(2, 14).withSpread(2, 14, 3, 2).rotate(2, 1)
        val out = d.lanes[2].hits.filter { (step, hit) -> step < 16 && step + hit.span > 16 }
        assertTrue("past the loop: $out", out.isEmpty())
    }

    /** Two bars, down to one, the hats filled, back to two: the hats play in the second bar too. */
    @Test
    fun aPadFilledOnAShortLoopPlaysWhenItGrowsAgain() {
        var d = drums().copy(steps = 32)
        d = d.fill(0, 4).fill(2, 4)
        d = d.withSteps(16).fill(2, 2).withSteps(32)
        assertTrue("hats of bar 2: ${d.lanes[2].hits.keys.filter { it >= 16 }}", d.lanes[2].hits.keys.any { it >= 16 })
    }

    /** A sound whose name ends with an emoji at the cut: no half letter shown. */
    @Test
    fun aLongNameIsNeverCutInTheMiddleOfAnEmoji() {
        assertFalse(PadSamples.nameFrom("a".repeat(39) + "\uD83D\uDD25 fin.wav").hasHalfLetter())
    }

    /** The slices' names cut the pad's name the same way. */
    @Test
    fun aSliceNameIsNeverCutInTheMiddleOfAnEmoji() {
        val slices = Slicer.toPads(PadSample("loop.wav", "a".repeat(33) + "\uD83D\uDD25"), Slicer.grid(2), 0)
        assertTrue(slices.none { it.second.name.hasHalfLetter() })
    }
}
