package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** C18T-N2: what a curve is said to do, and which tracks are basses. Each red test has its witness `control…`. */
class C18tN2ModelTest {
    // Y13: « Ce qui joue » and the points past the loop's end.
    private val rise = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)).withStepLine(0, 0f, 31, 1f)

    private fun acting(steps: Int, lane: AutomationLane) = Project(drums = DrumPattern(steps = steps).toggle(0, 0), automation = listOf(lane))
    private fun last(p: Project) = p.whatActs(0).filterIsInstance<Acting.Moves>().single().shape.last

    @Test fun aRiseCutByAShorterLoopEndsWhereItIsHeard() = assertEquals(0.48f, last(acting(16, rise)), 0.03f)

    @Test fun controlTheWholeRiseIsHeardOverTwoBars() = assertEquals(1f, last(acting(32, rise)), 0.03f)

    @Test fun aCurveWhosePointsAreAllPastTheLoopIsNotMoving() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(0 to List(128) { if (it in 16..31) (it - 16) / 15f else null }))
        assertNull(lane.shapeIn(acting(16, lane), 0))
    }

    /** The song's view hears each part's own length too. */
    @Test fun overTheWholeSongTheRiseEndsWhereItIsHeard() {
        assertEquals(0.48f, rise.shapeIn(acting(16, rise), null)!!.last, 0.03f)
        // A second part twice as long plays the whole of it.
        val two = acting(16, rise).let { it.copy(scenes = listOf(Scene("A", drums = it.drums), Scene("B", drums = DrumPattern(steps = 32).toggle(0, 0)))) }
        assertEquals(1f, rise.shapeIn(two, null)!!.last, 0.03f)
        assertEquals(0.48f, rise.shapeIn(two, 0)!!.last, 0.03f)
    }

    /** A curve with a loop of its own (longer than the drums') is heard over that loop. */
    @Test fun controlACurveWithItsOwnLoopIsHeardOverIt() = assertEquals(1f, last(acting(16, rise.copy(loopSteps = 32))), 0.03f)

    // 60a: a track called « Basson » is not a bass.
    @Test fun aBassoonIsNotTreatedAsABass() = assertNotEquals(SoundKind.BASS, SoundKind.ofName("Basson"))

    @Test fun aBassoonTrackIsWhatItsSoundIs() = assertEquals(null, SoundKind.ofName("Bassoon 2"))

    @Test fun controlOtherBassesAreBasses() = listOf("Bass", "Contrebasse", "Sub 808", "Basse et basson", "Bass son").forEach { assertEquals(it, SoundKind.BASS, SoundKind.ofName(it)) }

    @Test fun controlABassIsABass() = assertEquals(SoundKind.BASS, SoundKind.ofName("Basse"))
}
