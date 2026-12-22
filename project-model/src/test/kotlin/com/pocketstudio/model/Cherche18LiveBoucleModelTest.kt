package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone live: a pad's own loop when a drum cell of the Live is copied, emptied or recorded again. */
class Cherche18LiveBoucleModelTest {
    /** A: a kick that loops over 3 steps; B: empty. */
    private fun twoBricks(): Project {
        val a = DrumPattern().toggle(0, 0).withLaneLength(0, 3)
        return Project(scenes = listOf(Scene("A", drums = a), Scene("B")), scene = 0, drums = a).sanitized()
    }

    private fun Project.kick(brick: Int) = allScenes[brick].drums.lanes[0]

    /** The steps of one bar at which the kick is heard in [brick]. */
    private fun Project.heard(brick: Int): List<Int> {
        val d = allScenes[brick].drums
        return (0 until 16).filter { (it % d.lanes[0].loopSteps(d.steps)) in d.lanes[0].hits }
    }

    @Test
    fun aCopiedDrumCellSoundsLikeTheOneCopied() {
        val p = twoBricks()
        assertEquals(listOf(0, 3, 6, 9, 12, 15), p.heard(0))
        val out = p.withCopiedCell(SongPart.DRUMS, 0, SongPart.DRUMS, 1)!!
        assertEquals(p.heard(0), out.heard(1))
    }

    @Test
    fun aDrumCellCopiedOntoAnEmptiedOneSoundsLikeTheOneCopied() {
        // A is square with a kick on 0 and 14. The kick of B looped over 12 steps; its cell is emptied, its 303 line stays.
        val a = DrumPattern().toggle(0, 0).toggle(0, 14)
        val line = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) })
        val b = Scene("B", drums = DrumPattern().toggle(0, 4).withLaneLength(0, 12), acid = line)
        val p = Project(scenes = listOf(Scene("A", drums = a), b), scene = 0, drums = a).sanitized()
        val emptied = p.withClearedCell(SongPart.DRUMS, 1)!!
        val out = emptied.withCopiedCell(SongPart.DRUMS, 0, SongPart.DRUMS, 1)!!
        assertEquals(p.heard(0), out.heard(1))
    }

    @Test
    fun whatIsPlayedInAnEmptiedDrumCellIsHeard() {
        val a = DrumPattern().toggle(0, 0).withLaneLength(0, 12)
        val p = Project(scenes = listOf(Scene("A", drums = a)), scene = 0, drums = a).sanitized()
        val emptied = p.withClearedCell(SongPart.DRUMS, 0)!!
        val hits = listOf(PlayedMemory.KeptHit(0, 1f, 0.0), PlayedMemory.KeptHit(0, 1f, 14.0))
        val out = emptied.withRecordedCell(SongPart.DRUMS, 0, emptyList(), hits, 0.0, 16.0)!!
        assertEquals(setOf(0, 14), out.kick(0).hits.keys)
        assertEquals(listOf(0, 14), out.heard(0))
    }

    /** Witness: with square pads, the copy and the recording are heard as they are. */
    @Test
    fun squarePadsAreCopiedAndRecordedAsTheyAre() {
        val a = DrumPattern().toggle(0, 0).toggle(0, 14)
        val p = Project(scenes = listOf(Scene("A", drums = a), Scene("B")), scene = 0, drums = a).sanitized()
        assertEquals(listOf(0, 14), p.withCopiedCell(SongPart.DRUMS, 0, SongPart.DRUMS, 1)!!.heard(1))
        val hits = listOf(PlayedMemory.KeptHit(0, 1f, 0.0), PlayedMemory.KeptHit(0, 1f, 14.0))
        assertEquals(listOf(0, 14), p.withClearedCell(SongPart.DRUMS, 0)!!.withRecordedCell(SongPart.DRUMS, 0, emptyList(), hits, 0.0, 16.0)!!.heard(0))
    }
}
