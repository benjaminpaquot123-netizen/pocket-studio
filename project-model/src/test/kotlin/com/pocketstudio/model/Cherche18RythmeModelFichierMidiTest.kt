package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the MIDI file's drums against what the engine plays. Red on the frozen code. */
class Cherche18RythmeModelFichierMidiTest {
    private fun drums(d: DrumPattern, swing: Double = 0.0): List<MidiNote> =
        MidiFile.read(MidiFile.export(Project(tempoBpm = 120.0, drums = d, swing = swing), song = false)).notes
            .filter { it.channel == MidiFile.DRUM_CHANNEL }.sortedBy { it.start }

    private fun roll(ramp: Int) = drums(DrumPattern().toggle(2, 4).withRoll(2, 4, 4, ramp)).map { it.velocity }

    /** Green control: a plain roll falls a little, as the engine plays it. */
    @Test
    fun control_aPlainRollFallsALittle() = assertEquals(listOf(127, 108, 92, 78), roll(0))

    /** The engine: from half the velocity up to all of it (Engine.cpp, queueStepHits, ramp 2). */
    @Test
    fun aRisingRollRisesInTheFile() {
        val v = roll(1)
        assertEquals(4, v.size)
        assertTrue("« ↗ Montant » written $v", v == v.sorted() && v.first() < v.last())
    }

    /** The engine: down to half the velocity (ramp 3), in even falls. */
    @Test
    fun aFallingRollEndsAtHalfInTheFile() {
        val v = roll(-1)
        assertTrue("« ↘ Descendant » written $v, the last hit is heard at 64", v.last() in 62..66)
    }

    private fun triplet(step: Int, swing: Double) = drums(DrumPattern().toggle(2, step).withSpread(2, step, 3, 2), swing).map { it.start }

    @Test
    fun control_aTripletWithoutSwingIsEven() = assertEquals(listOf(0, 16, 32), triplet(0, 0.0))

    @Test
    fun aTripletStaysEvenWithTheSwing() = assertEquals(listOf(0, 16, 32), triplet(0, 0.5))

    /** The same triplet from an odd step: it starts late with the swing (36), then runs evenly. */
    @Test
    fun aTripletFromAnOddStepStaysEvenWithTheSwing() {
        val at = triplet(1, 0.5)
        assertEquals("written at $at", listOf(16, 16), at.zipWithNext { a, b -> b - a })
    }

    private fun late(ms: Float) = drums(DrumPattern().toggle(2, 4).let { d ->
        d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 2) l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(offset = ms) }) else l })
    }).single().start

    @Test
    fun control_aHitOnTheGridIsWrittenOnTheGrid() = assertEquals(96, late(0f))

    /** 40 ms at 120 BPM (96 ticks a beat of 500 ms): 7.7 ticks. */
    @Test
    fun aHitMovedLateIsWrittenLate() = assertTrue("moved 40 ms late, written at ${late(40f)}", late(40f) in 102..106)
}
