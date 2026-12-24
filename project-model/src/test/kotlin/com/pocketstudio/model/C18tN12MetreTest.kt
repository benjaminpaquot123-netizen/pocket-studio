package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N12, defect 4 (left by C18T-71): a loop grown while a time signature is tried loses nothing, the try kept or undone. */
class C18tN12MetreTest {
    private fun Project.metre(beats: Int) = withBeatsPerBar(beats).sanitized()
    private fun Project.saved() = ProjectJson.decode(ProjectJson.encode(this))
    private fun drums(vararg at: Int, steps: Int = 16) = at.fold(DrumPattern(steps = steps)) { d, s -> d.toggle(0, s) }
    private fun of(d: DrumPattern) = Project(drums = d).sanitized()
    private fun Project.drums(change: (DrumPattern) -> DrumPattern) = copy(drums = change(drums)).sanitized()
    private fun Project.hits(lane: Int = 0) = drums.lanes[lane].hits.keys.filter { it < drums.steps }.toSet()

    /** The fourth beat's hit, silent in 3/4, is back in 4/4 in both bars. */
    @Test
    fun theFourthBeatComesBackWhenTheLoopWasGrownInThreeFour() {
        val grown = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24) }
        assertEquals("control: heard in 3/4", setOf(0, 6, 12, 18), grown.hits())
        val back = grown.metre(4)
        assertEquals(32, back.drums.steps)
        assertEquals("the hit of the fourth beat is lost", setOf(0, 6, 13, 16, 22, 29), back.hits())
        assertEquals("the same, saved and opened meanwhile", back.drums, grown.saved().metre(4).drums)
    }

    /** The grown loop comes back exactly as it was in the signature it was grown in, whatever was tried after it. */
    @Test
    fun theLoopGrownComesBackTheSameAfterOtherMetres() {
        for (hits in listOf(intArrayOf(0, 6, 13), intArrayOf(0, 8), intArrayOf(0, 4, 8, 12, 15))) {
            val grown = of(drums(*hits)).metre(3).drums { it.withSteps(24) }
            for (tries in listOf(listOf(4), listOf(5), listOf(4, 5), listOf(2, 7), listOf(5, 4, 6))) {
                val back = tries.fold(grown) { p, b -> p.metre(b).saved() }.metre(3)
                assertEquals("${hits.toList()} through $tries", grown.drums, back.drums)
                assertEquals("${hits.toList()} through $tries, then 4/4", grown.metre(4).drums, back.metre(4).drums)
            }
        }
    }

    /** From 3/4 grown to a third signature, then the first one: the fourth beat is still there. */
    @Test
    fun theFourthBeatComesBackThroughAThirdMetre() {
        val grown = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24) }
        assertTrue("silent for good", grown.metre(5).metre(4).hits().containsAll(setOf(0, 6, 13)))
    }

    /** A hit put, one taken out, in the grown loop: the bars left out come back, and the change stays. */
    @Test
    fun aGrownLoopWorkedOnLosesNothingEither() {
        val grown = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24).toggle(1, 14).toggle(0, 18).toggle(1, 3) }
        val back = grown.metre(4)
        assertEquals(setOf(0, 6, 13, 16, 29), back.hits())
        assertEquals("the hits put by hand: first bar, second bar", setOf(3, 18), back.hits(1))
        assertEquals("the try again: as it was worked on", grown.drums, back.metre(3).drums)
    }

    /** What is changed once the try is kept stays. */
    @Test
    fun aHitPutAfterTheTryStays() {
        val kept = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24) }.metre(4).drums { it.toggle(2, 5) }
        assertEquals(setOf(5), kept.metre(3).hits(2))
        assertEquals(setOf(0, 6, 13, 16, 22, 29), kept.metre(3).metre(4).hits())
    }

    /** A hit put by hand on the fifth beat of 5/4, 4/4 tried and made two bars: back in 5/4 it is there. */
    @Test
    fun aHitOfTheFifthBeatSurvivesALoopGrownInFourFour() {
        val five = of(drums(0, 8)).metre(5).drums { it.toggle(1, 18) }
        val back = five.metre(4).drums { it.withSteps(32) }.metre(5)
        assertEquals(40, back.drums.steps)
        assertTrue("the hit of the fifth beat is lost", 18 in back.hits(1))
    }

    /** Every scene, not only the one shown; a scene moved meanwhile keeps its own. */
    @Test
    fun theOtherScenesLoseNothingEither() {
        val p = of(drums(0, 6, 13)).let { it.copy(scenes = listOf(it.currentSceneContent(), Scene("B", drums = drums(0, 5, 14)))) }.sanitized().metre(3)
        val grown = p.editScene(1) { it.copy(drums = it.drums.withSteps(24)) }.drums { it.withSteps(24) }
        val back = grown.metre(4)
        assertEquals(listOf(setOf(0, 6, 13, 16, 22, 29), setOf(0, 5, 14, 16, 21, 30)), back.allScenes.map { s -> s.drums.lanes[0].hits.keys.filter { it < s.drums.steps }.toSet() })
        assertEquals(grown.allScenes.map { it.drums }, back.metre(3).allScenes.map { it.drums })
    }

    /** A damaged file never crashes the opening nor the next signature. */
    @Test
    fun aDamagedMemoryOfTheGrownLoopIsHarmless() {
        val p = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24) }.metre(4)
        val text = ProjectJson.encode(p)
        assertTrue("control: something is remembered", text.contains("\"metreBefore\""))
        for (bad in listOf(text.replace("\"steps\":24", "\"steps\":-7"), text.replace("\"steps\": 24", "\"steps\": -7"), text.replace("\"scene\":0", "\"scene\":99"))) {
            assertEquals(p.hits(), ProjectJson.decode(bad).sanitized().hits())
            ProjectJson.decode(bad).metre(3).metre(4)
        }
    }

    /** Control: a loop not grown writes nothing new, and comes back as before. */
    @Test
    fun controlALoopNotGrownIsAsBefore() {
        val p = of(drums(0, 6, 13))
        assertEquals(p, p.metre(3).metre(4))
    }

    private val worked get() = of(drums(0, 6, 13)).metre(3).drums { it.withSteps(24) }.drums { it.toggle(0, 15) }
    private fun Project.played() = drums.lanes[0].hits.keys.filter { it < drums.steps }.sorted()

    /** Grown, changed by hand, then grown again: what the signature left out still comes back. */
    @Test
    fun aGrownLoopChangedByHandThenGrownAgainLosesNothing() {
        val p = worked.drums { it.withSteps(48) }
        assertEquals(listOf(0, 6, 13, 16, 19, 22, 29, 32, 38, 45, 48, 51, 54, 61), p.metre(4).played())
        assertEquals(p.drums, p.metre(4).metre(3).drums)
        assertEquals(p.drums, p.metre(4).metre(6).metre(3).drums)
    }

    /** Grown, changed by hand, then shortened: the same, and the hits written by hand wait past the end. */
    @Test
    fun aGrownLoopChangedByHandThenShortenedLosesNothing() {
        val p = worked.drums { it.withSteps(12) }
        assertEquals(listOf(0, 6, 13), p.metre(4).played())
        assertEquals(p.drums, p.metre(4).metre(3).drums)
        assertEquals(listOf(0, 6, 12, 15, 18), p.drums { it.withSteps(24) }.played())
    }

    /** Shortened under the loop first tried: its hidden bar waits whole, for when the loop is long again. */
    @Test
    fun theHiddenBarOfAGrownLoopChangedByHandWaitsWhole() {
        val p = of(drums(0, 13, 16, 29, steps = 32)).metre(3).drums { it.withSteps(48) }.drums { it.toggle(0, 27) }.drums { it.withSteps(12) }
        val back = p.metre(4)
        assertEquals(listOf(0, 13), back.played())
        assertEquals("the hit of the hidden bar is lost", listOf(0, 13, 16, 29), back.drums { it.withSteps(32) }.played())
        assertEquals(p.drums, back.metre(3).drums)
        assertEquals("the same, saved and opened meanwhile", p.drums, back.saved().metre(3).drums)
    }
}
