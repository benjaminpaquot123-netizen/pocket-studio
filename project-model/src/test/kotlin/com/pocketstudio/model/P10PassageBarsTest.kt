package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** P-10 (S-11-1): eight bars taken from a song make eight bars, at every tempo and wherever they are taken. */
class P10PassageBarsTest {
    private fun song(bpm: Double, firstBeat: Double = 0.0) =
        Remix(setId = "s", songBpm = bpm, firstBeat = firstBeat, seconds = 1200.0, followTempo = true)

    private fun steps(bpm: Double, firstBeat: Double, fromBar: Int) =
        Project(tempoBpm = bpm, remix = song(bpm, firstBeat).onlyPassage(fromBar, 8)).remixSteps()

    @Test
    fun eightBarsFromBar33At110AreEightBars() = assertEquals(8 * 16, steps(110.0, 0.0, fromBar = 32))

    @Test
    fun eightBarsAreEightBarsAtEveryTempoWhereverTheyAreTaken() {
        val wrong = listOf(0, 8, 12, 32, 64, 200, Remix.MAX_START_BAR).flatMap { bar ->
            (600..2000).flatMap { t -> listOf(0.0, 0.37).filter { steps(t / 10.0, it, bar) != 8 * 16 }.map { "bar $bar at ${t / 10.0}" } }
        }
        assertTrue("${wrong.size} wrong: ${wrong.take(8)}", wrong.isEmpty())
    }

    /** A piece put on a step by hand counts from the start the engine plays (a whole frame): it stays on its steps too. */
    @Test
    fun aPieceEndingOnAStepAddsNoStep() {
        val wrong = (80..175).filter { bpm ->
            val r = song(bpm.toDouble()).copy(startBar = 200)
            val start = r.startFrame(48_000) / 48_000.0
            val clip = StemClip(start, start, 128 * 15.0 / bpm)
            Project(tempoBpm = bpm.toDouble(), remix = r.copy(stems = r.stems.map { it.copy(clips = listOf(clip)) })).remixSteps() != 128
        }
        assertTrue("wrong at $wrong", wrong.isEmpty())
    }
}
