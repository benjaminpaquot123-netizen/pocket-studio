package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: a pad already looping when ● starts, the measure changed during a take. */
class Cherche18LivePhaseModelTest {
    private val loop = LiveClip("m.wav", "Mélodie", beats = 8)

    /** A loop of two bars launched at step [launched], heard at step [at]: how far in its loop it is, as the engine plays it. */
    private fun heard(launched: Int, at: Int) = Math.floorMod(at - launched, loop.beats * 4)

    /** How far in the loop the take has it at step [at] (each span plays its sound from its beginning). */
    private fun written(from: Int, at: Int): Int {
        val s = LivePadTake.spans(listOf(loop), setOf(0), emptyList(), from, from + 64, 4).single()
        return Math.floorMod(at - s.from.toInt(), loop.beats * 4)
    }

    /** Witness: ● starts just as the loop starts again. */
    @Test
    fun aLoopStartingAgainWithTheTakeIsInPlace() = assertEquals(heard(0, 40), written(32, 40))

    /** ● starts in the middle of the loop: the take has it where it was heard. */
    @Test
    fun aLoopInItsMiddleWhenTheTakeStartsKeepsItsPlace() =
        assertEquals("steps into the loop at step 40", heard(16, 40), written(32, 40))

    private fun project() = Project(scenes = listOf(Scene("A", drums = DrumPattern().toggle(0, 0)), Scene("B", drums = DrumPattern().toggle(1, 0))), scene = 0, drums = DrumPattern().toggle(0, 0)).sanitized()

    /** The song written from 8 bars of 4 beats, brick B launched half way, the measure as it is when the take ends: its length and where B starts, in steps. */
    private fun written(beatsAtTheEnd: Int): Pair<Int, Int> {
        val take = PerformanceTake(0, LiveState.on(0, 0))
        for (slot in 0 until LiveSlots.COUNT) take.launched(slot, 1, 64)
        val p = project().withBeatsPerBar(beatsAtTheEnd)
        val song = p.writeTake(take, 128, append = false).project
        val lengths = song.song.map { song.partSteps(it) }
        return lengths.sum() to lengths.first()
    }

    /** Witness: the measure unchanged. */
    @Test
    fun aTakeInFourBeatsKeepsItsLength() = assertEquals(128 to 64, written(4))

    /** « Temps par mesure » moved during the take: brick B still comes when it was launched. */
    @Test
    fun theMeasureChangedDuringATakeKeepsItsLaunches() = assertEquals("song length and start of B, in steps", 128 to 64, written(3))
}
