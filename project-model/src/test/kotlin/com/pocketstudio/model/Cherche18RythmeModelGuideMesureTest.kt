package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideSignatures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** CHERCHE-18, zone « rythme », seen elsewhere: the Guide's measures are out of date though nothing heard changed. Red on the frozen code. */
class Cherche18RythmeModelGuideMesureTest {
    /** Two parts with a kick each; part B's drums are [stepsB] long, and one of its pads loops over [laneB]. */
    private fun song(stepsB: Int = 16, laneB: Int = 0): Project {
        val a = DrumPattern().toggle(0, 0)
        val b = a.copy(steps = stepsB, lanes = a.lanes.mapIndexed { i, l -> if (i == 1) l.copy(length = laneB) else l })
        return Project(name = "Guide", scenes = listOf(Scene("A", a), Scene("B", b)), scene = 0, drums = a).sanitized()
    }

    private fun sameAfterShowingB(p: Project) = assertEquals("another part shown, nothing heard changed", GuideSignatures.sound(p), GuideSignatures.sound(p.switchScene(1)))

    @Test
    fun control_partsOfTheSameLengthsKeepTheMeasures() = sameAfterShowingB(song())

    @Test
    fun control_anotherTempoIsAnotherSound() = assertNotEquals(GuideSignatures.sound(song()), GuideSignatures.sound(song().copy(tempoBpm = 91.0)))

    @Test
    fun aPartOfAnotherLengthShownKeepsTheMeasures() = sameAfterShowingB(song(stepsB = 32))

    @Test
    fun aPartWhosePadLoopsAloneShownKeepsTheMeasures() = sameAfterShowingB(song(laneB = 12))

    @Test
    fun loopingThePartKeepsTheMeasures() = song().let { assertEquals(GuideSignatures.sound(it), GuideSignatures.sound(it.copy(loopPart = !it.loopPart))) }
}
