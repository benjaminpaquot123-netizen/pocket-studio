package com.pocketstudio.app.rhythm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** S-88-3: in a long sound, an attack a moment away from a cut by hand is still found. */
class P35SlicerTest {
    private val seconds = 60.0
    private fun at(s: Double) = (s / seconds).toFloat()

    @Test fun inALongSoundAnAttackNearACutByHandIsFound() {
        val placed = listOf(at(30.0))
        val found = listOf(0f, at(10.0), at(30.1), at(45.0))
        val same = Slicer.sameFor(seconds)
        assertEquals(listOf(0f, at(10.0), at(30.0), at(30.1), at(45.0)), Slicer.withPlaced(found, placed, 16, same))
        // Two places left for the attacks: the one near the cut counts, so fewer are asked.
        val asked = mutableListOf<Int>()
        Slicer.attacksBeside(placed, 4, same) { n -> asked += n; found.take(n) }
        assertTrue("fewer asked: $asked", asked.last() < 4)
    }

    @Test fun anAttackOnTheCutIsStillThatCut() {
        val placed = listOf(at(30.0))
        assertEquals(listOf(0f, at(30.0)), Slicer.withPlaced(listOf(0f, at(30.01)), placed, 16, Slicer.sameFor(seconds)))
        // A short sound keeps the width it had.
        assertEquals(listOf(0f, 0.5f), Slicer.withPlaced(listOf(0f, 0.5015f), listOf(0.5f), 16, Slicer.sameFor(2.0)))
    }
}
