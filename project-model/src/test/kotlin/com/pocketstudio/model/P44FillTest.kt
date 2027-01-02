package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-44, S-n12-2: « Remplir » reaches the end of the part, made shorter before or not. */
class P44FillTest {
    private fun Project.metre(beats: Int) = withBeatsPerBar(beats).sanitized()
    private fun Project.drums(change: (DrumPattern) -> DrumPattern) = copy(drums = change(drums)).sanitized()

    private fun filled(shorter: Boolean): Set<Int> {
        var p = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().metre(3).drums { it.withSteps(24) }.drums { it.toggle(0, 14) }
        if (shorter) p = p.drums { it.withSteps(12) }
        return p.drums { it.fill(1, 2) }.drums { it.withSteps(24) }.drums.lanes[1].hits.keys.filter { it < 24 }.toSet()
    }

    @Test
    fun fillReachesTheEndOfAPartMadeShorter() = assertEquals((0 until 24 step 2).toSet(), filled(shorter = true))

    @Test
    fun control_fillOfAPartLeftAsItIs() = assertEquals((0 until 24 step 2).toSet(), filled(shorter = false))
}
