package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * REV-L1091: a triplet placed at the end of the loop, then the pad's loop (or the pattern) made
 * shorter: no stroke falls past the loop's end, onto the next turn. The hits are read as the app
 * sends them to the engine: each one through [Hit.within], with its pad's loop.
 */
class RepEcouteTrioletTest {
    private val hat = StarterWizard.Role.Hat.lane

    private fun withTriplet(step: Int, repeats: Int, span: Int): DrumPattern {
        val d = DrumPattern().setHit(hat, step, true).withSpread(hat, step, repeats, span)
        assertEquals("the triplet is placed", span, d.lanes[hat].hits.getValue(step).span)
        return d
    }

    /** The strokes heard on one turn of the pad's loop, in steps from its start. */
    private fun DrumPattern.strokes(): List<Double> {
        val loop = lanes[hat].loopSteps(steps)
        return lanes[hat].hits.filterKeys { it < loop }.flatMap { (step, hit) ->
            val sent = hit.within(step, loop)
            (0 until sent.repeats).map { step + it * sent.span.toDouble() / sent.repeats }
        }
    }

    @Test
    fun aPadLoopShortenedUnderATripletLeavesNoStrokeOnTheNextTurn() {
        for ((repeats, span) in listOf(3 to 2, 3 to 4, 6 to 4)) {
            val step = 16 - span
            val whole = withTriplet(step, repeats, span)
            for (loop in step + 1 until 16) {
                val strokes = whole.withLaneLength(hat, loop).strokes()
                assertTrue("$repeats over $span at $step, loop of $loop: $strokes", strokes.isNotEmpty() && strokes.all { it < loop })
                assertEquals("its first stroke stays on its step", step.toDouble(), strokes.first(), 0.0)
            }
        }
    }

    @Test
    fun aPatternShortenedUnderATripletLeavesNoStrokeOnTheNextTurn() {
        val long = DrumPattern().withSteps(16).setHit(hat, 10, true).withSpread(hat, 10, 3, 4)
        val short = long.withSteps(12)
        assertEquals(12, short.steps)
        val strokes = short.strokes()
        assertTrue("$strokes", strokes.isNotEmpty() && strokes.all { it < 12 })
    }

    @Test
    fun theLoopLengthenedAgainTheTripletIsWhole() {
        val whole = withTriplet(14, 3, 2)
        val back = whole.withLaneLength(hat, 15).withLaneLength(hat, 16)
        assertEquals(whole.strokes(), back.strokes())
        assertEquals(3, back.strokes().size)
    }
}
