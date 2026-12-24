package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N3, left over from lot 25: « Fill à la fin » looks at my part only, never at the one next to it. */
class C18tN3PartsModelTest {
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)

    /** A part of four bars, then one of a single bar, a scene each. */
    private fun neighbours(first: String, second: String): Project = Project(
        drums = drums, scenes = listOf(Scene("A", drums, label = first), Scene("B", drums, label = second)),
        song = listOf(SongPart(0, 4), SongPart(1, 1)),
    ).sanitized()

    private fun checkFirstCanStillGetItsFill(p: Project) {
        val filled = p.fillAtEnd(1)
        assertTrue("control: the one-bar part is a fill now", filled.endsOnFill(1))
        assertFalse("the part before it is said to end on a fill", filled.endsOnFill(0))
        assertEquals("fills once the first part has its own", 2, filled.fillAtEnd(0).let { q -> q.song.count { q.isFillPart(it) } })
    }

    @Test
    fun theFillOfDrop2IsNotTheOneOfDrop1() = checkFirstCanStillGetItsFill(neighbours("Drop 1", "Drop 2"))

    @Test
    fun theFillOfDrop2IsNotTheOneOfDrop() = checkFirstCanStillGetItsFill(neighbours("Drop", "Drop 2"))

    @Test
    fun theFillOfAPartWithoutANameIsNotTheOneOfItsNeighbour() = checkFirstCanStillGetItsFill(neighbours("", ""))

    @Test
    fun theFillOfAPartThatPlaysTheSameSceneIsNotTheOneOfItsNeighbour() =
        checkFirstCanStillGetItsFill(neighbours("Drop", "Autre").let { p -> p.copy(song = listOf(SongPart(0, 4), SongPart(0, 1))) })

    /** Control: my part's own fill stays its own, varied, made longer or shorter since. */
    @Test
    fun controlAPartKeepsItsOwnFill() {
        for ((a, b) in listOf("Drop 1" to "Drop 2", "Drop" to "Pont", "" to "")) {
            val p = neighbours(a, b).fillAtEnd(0)
            assertTrue("« $a », just filled", p.endsOnFill(0))
            assertTrue("« $a », varied", p.variationOfPart(0).endsOnFill(0))
            for (bars in listOf(2, 7)) assertTrue("« $a », $bars bars long", p.copy(song = listOf(p.song[0].copy(repeats = 1, bars = bars)) + p.song.drop(1)).endsOnFill(0))
        }
    }
}
