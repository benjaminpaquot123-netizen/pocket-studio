package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot RESTES: what was left of the composition and bench sorts, on the model side. */
class RestesModelTest {
    /** R2 (S-g21): a tutorial's project has no style (its Guide, chords and acid stay as they are), yet aims at its course's. */
    @Test
    fun r2UnstyledProjectInADrillCourseAimsAtDrill() {
        val p0 = Project(name = "")
        assertEquals(null, p0.style)
        val p = p0.copy(mixer = LoudnessTargets.withTarget(p0.mixer, LoudnessTarget.AUTO))
        val none: Float? = LoudnessTargets.of(p)
        assertEquals("outside a course: the hand-made default", LoudnessTargets.DEFAULT_LUFS as Float?, none)
        val drill: Float? = LoudnessTargets.of(p, courseStyle = "drill")
        assertEquals("in a drill course: drill's target", -8.5f as Float?, drill)
        assertEquals("drill", LoudnessTargets.styleOf(p, "drill"))
        // A project's own style wins over the course's.
        val techno = p.copy(style = "techno")
        assertEquals(LoudnessTargets.of(techno), LoudnessTargets.of(techno, courseStyle = "drill"))
    }
}
