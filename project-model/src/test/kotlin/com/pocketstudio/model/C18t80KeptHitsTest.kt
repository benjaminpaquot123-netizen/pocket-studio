package com.pocketstudio.model

import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-80: a hit kept on a pad with its own loop is heard. */
class C18t80KeptHitsTest {
    private fun twoParts(): Project {
        val drums = Project().drums.let { d ->
            d.copy(lanes = d.lanes.toMutableList().also { it[0] = it[0].copy(hits = mapOf(0 to Hit(), 3 to Hit()), length = 6) })
        }
        val p = Project(drums = drums)
        return p.copy(scenes = listOf(p.sceneOf(), Scene())).sanitized()
    }

    private fun Project.sceneOf() = allScenes[scene]

    /** « Garder » pad hits on a pad with its own shorter loop: what was played is heard. */
    @Test
    fun keptHitsOnAPadWithItsOwnLoopAreHeard() {
        val drums = twoParts().drums.withLaneLength(0, 6)
        val capture = PlayedMemory.Capture(emptyList(), listOf(PlayedMemory.KeptHit(0, .8f, 10.0)), 0, 1, true)
        val lane = drums.withCaptured(capture, 16)!!.lanes[0]
        assertTrue("hits heard: ${lane.hits.keys}", lane.hits.keys.count { it < lane.loopSteps(16) } == 3)
    }
}
