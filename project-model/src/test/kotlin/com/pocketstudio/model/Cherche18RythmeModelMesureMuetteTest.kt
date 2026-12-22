package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme »: 3/4 tried, then 4/4 again, when the fourth beat was silent. Red on the frozen code. */
class Cherche18RythmeModelMesureMuetteTest {
    private fun hits(p: Project) = p.drums.lanes.map { it.hits.keys.sorted() }

    private fun back(d: DrumPattern) {
        val p = Project(drums = d).sanitized()
        assertEquals(hits(p), hits(p.withBeatsPerBar(3).withBeatsPerBar(4)))
    }

    /** Kick on beats 1 and 3, nothing on beat 4. */
    @Test
    fun aSilentFourthBeatComesBackSilent() = back(DrumPattern().toggle(0, 0).toggle(0, 8))

    /** One crash at the start of a loop of four bars. */
    @Test
    fun oneCrashInFourBarsStaysAlone() = back(DrumPattern(steps = 64).toggle(7, 0))

    /** Control: a hit on beat 4 comes back, nothing is added. */
    @Test
    fun control_aHitOnTheFourthBeatComesBack() = back(DrumPattern().toggle(0, 0).toggle(0, 8).toggle(2, 12))
}
