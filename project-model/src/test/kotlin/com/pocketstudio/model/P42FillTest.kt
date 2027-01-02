package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot P-42: the drummer's rolls and crashes on a beat whose pads loop on their own, or shorter than the bar. The bar with the
 * roll plays each hit once (S-68-3) and keeps the other pads (S-68-8). Witnesses: `control_…`.
 */
class P42FillTest {
    private val techno = StarterWizard.STYLES.first { it.form.sung.not() }
    private val shape = SongShape.shape(techno, StarterWizard.planFor(techno, techno.lines.filter { !it.off }.map { it.role }.toSet(), StarterWizard.defaultParts(techno), acid = techno.melody.acid != null))
    private val pad = 9  // no pad a roll writes

    /** [shape]'s song, every scene playing [drums]. */
    private fun song(drums: DrumPattern): Project {
        val scenes = List(shape.blocks.maxOf { it.scene } + 1) { Scene("P$it", drums = drums) }
        return Project(drums = drums, scenes = scenes, song = shape.blocks.map { SongPart(it.scene, bars = it.bars) }).sanitized()
    }

    private fun Project.filled() = DrumArrangement.withFillsAndCrashes(this, shape, techno, DrumHumanizer.Feel(), 7L, null)

    /** The steps of the song where [lane] is heard, a spread roll at its first step. */
    private fun Project.heard(lane: Int): List<Int> {
        val out = ArrayList<Int>()
        var at = 0
        for (part in song) {
            val d = allScenes[part.sceneFor(SongPart.DRUMS)].drums
            val from = part.fromBars(SongPart.DRUMS) * stepsPerBar
            val l = d.lanes[lane]
            for (s in 0 until partSteps(part)) if ((from + s) % l.loopSteps(d.steps) in l.hits) out += at + s
            at += partSteps(part)
        }
        return out
    }

    /** The song's bars that play a roll. */
    private fun Project.rolls(): List<Int> {
        val out = ArrayList<Int>()
        var bar = 0
        for (part in song) {
            if (SongPart.DRUMS in part.play) out += bar
            bar += partSteps(part) / stepsPerBar
        }
        return out
    }

    private fun beat(steps: Int, vararg lanes: Pair<Int, Pair<Int, List<Int>>>): DrumPattern {
        val map = lanes.toMap()
        return DrumPattern(steps = steps).let { d ->
            d.copy(lanes = d.lanes.mapIndexed { i, l -> map[i]?.let { (length, at) -> l.copy(length = length, hits = at.associateWith { Hit() }) } ?: l })
        }
    }

    /** What [lane] played before the roll (its last two beats apart) is what it plays with it. */
    private fun sameBut(drums: DrumPattern, lane: Int, untilStep: Int) {
        val before = song(drums)
        val after = before.filled()
        val rolls = after.rolls()
        assertTrue("the song has rolls", rolls.isNotEmpty())
        for (bar in rolls) {
            val kept = bar * 16 until bar * 16 + untilStep
            assertEquals("pad $lane, bar $bar", before.heard(lane).filter { it in kept }.map { it % 16 }, after.heard(lane).filter { it in kept }.map { it % 16 })
        }
    }

    @Test
    fun control_onABeatOfOneBarTheOtherPadsStay() = sameBut(beat(16, 0 to (0 to listOf(0, 4, 8, 12)), pad to (0 to listOf(2, 6, 10, 14))), pad, 16)

    // S-68-3.

    @Test
    fun aPadThatLoopsOnTwelveStepsIsPlayedWhereItIsInTheBarOfTheRoll() = sameBut(beat(16, 0 to (0 to listOf(0, 4, 8, 12)), pad to (12 to listOf(0, 5))), pad, 16)

    @Test
    fun aPadThatLoopsOnFourStepsKeepsItsHits() = sameBut(beat(16, 0 to (0 to listOf(0, 4, 8, 12)), pad to (4 to listOf(2))), pad, 16)

    /** The clap and the snare a roll writes: on a loop of their own, the hits of the roll are heard once, where it writes them. */
    @Test
    fun aRollOnPadsWithALoopOfTheirOwnIsTheOneOfAPlainBeat() {
        val plain = (0 until 16).filter { it % 4 == 0 }
        val own = song(beat(16, 0 to (0 to plain), 1 to (4 to listOf(0)), 2 to (4 to listOf(0)), 3 to (4 to listOf(0)))).filled()
        val same = song(beat(16, 0 to (0 to plain), 1 to (0 to plain), 2 to (0 to plain), 3 to (0 to plain))).filled()
        assertEquals(same.rolls(), own.rolls())
        for (lane in 0 until DrumPattern.PAD_COUNT) assertEquals("pad $lane", same.heard(lane), own.heard(lane))
    }

    // S-68-8.

    @Test
    fun onABeatOfEightStepsTheOtherPadsStay() = sameBut(beat(8, 0 to (0 to listOf(0, 4)), pad to (0 to listOf(2, 6))), pad, 16)

    @Test
    fun onABeatOfEightStepsTheRollIsTheOneOfTheBarWritten() {
        val eight = song(beat(8, 0 to (0 to listOf(0, 4)), 1 to (0 to listOf(4)), 3 to (0 to listOf(2, 6)))).filled()
        val bar = song(beat(16, 0 to (0 to listOf(0, 4, 8, 12)), 1 to (0 to listOf(4, 12)), 3 to (0 to listOf(2, 6, 10, 14)))).filled()
        assertEquals(bar.rolls(), eight.rolls())
        for (lane in 0 until DrumPattern.PAD_COUNT) assertEquals("pad $lane", bar.heard(lane), eight.heard(lane))
    }

    /** A triplet that runs into the roll stops where the roll starts: its last hit is not heard on top of the roll's. */
    @Test
    fun aTripletBeforeTheRollIsNotHeardOnTopOfIt() {
        for (pad in listOf(1, 2, 3)) {
            val plain = beat(16, 0 to (0 to listOf(0, 4, 8, 12)), 1 to (0 to listOf(4)), 2 to (0 to listOf(4)), 3 to (0 to listOf(0, 2, 4)))
            val drums = plain.copy(lanes = plain.lanes.mapIndexed { i, l -> if (i == pad) l.copy(hits = l.hits + (7 to Hit(repeats = 3, span = 2))) else l })
            val after = song(drums).filled()
            assertTrue("the song has rolls", after.rolls().isNotEmpty())
            for (part in after.song) after.allScenes[part.sceneFor(SongPart.DRUMS)].drums.lanes.forEachIndexed { i, l ->
                l.hits.forEach { (at, h) -> assertEquals("pad $i, hits under the triplet of step $at", emptyList<Int>(), (at + 1 until at + h.span).filter { it in l.hits }) }
            }
        }
    }

    /** Away from the roll, a spread hit plays as in the other bars (a project never keeps a hit under it: sanitized). */
    @Test
    fun control_aSpreadHitAwayFromTheRollKeepsItsLength() {
        val spread = Hit(repeats = 3, span = 4)
        val plain = beat(16, 0 to (0 to listOf(0, 4, 8, 12)), 1 to (0 to listOf(4)), 3 to (0 to listOf(0, 2, 4)))
        val after = song(plain.copy(lanes = plain.lanes.mapIndexed { i, l -> if (i == 3) l.copy(hits = l.hits + (0 to spread)) else l })).filled()
        assertTrue("the song has rolls", after.rolls().isNotEmpty())
        for (part in after.song) assertEquals(spread, after.allScenes[part.sceneFor(SongPart.DRUMS)].drums.lanes[3].hits[0])
    }
}
