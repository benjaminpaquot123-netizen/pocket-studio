package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

/**
 * CHERCHE-18, zone « rythme »: « Génère-moi un pattern » on a 303 line that was shortened: the bar put
 * aside comes back transposed. Red on the frozen code.
 */
class Cherche18RythmeAcideMesureCacheeTest {
    /** Two bars written on C, shortened to one, generated in [root]'s minor key, two bars again: the pitch of step 16. */
    private fun hiddenPitch(root: Int, note: Int = 0): Int {
        val steps = List(AcidPattern().steps.size) { if (it == 16) AcidStep(note = note, octave = 1, gate = true) else AcidStep() }
        val p = Project(harmony = Harmony(root, Scale.Minor), acid = AcidPattern(root = 36, length = 16, steps = steps))
        val out = WizardAcid.generateFor(p, Random(1)).copy(length = 32)
        val st = out.steps[16]
        return out.root + st.note + 12 * st.octave
    }

    @Test
    fun theBarPutAsideComesBackAtItsOwnPitch() = assertEquals(48, hiddenPitch(root = 9))

    @Test
    fun control_inTheSameKeyItComesBackAsWritten() = assertEquals(48, hiddenPitch(root = 0))

    /** The key is the line's own: only the snap to the scale can move an E, which is not in C minor. */
    @Test
    fun aNoteOutsideTheScaleInTheBarPutAsideIsLeftAlone() = assertEquals(52, hiddenPitch(root = 0, note = 4))
}
