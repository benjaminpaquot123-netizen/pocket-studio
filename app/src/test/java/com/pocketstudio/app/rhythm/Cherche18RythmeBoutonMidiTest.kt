package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.insertsOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, « rythme »: a controller's knob learnt on an effect, once the effect is moved or replaced. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeBoutonMidiTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    private fun params(slot: Int) = vm.project.value.insertsOf(0)[slot].params.toList()

    @Before
    fun open() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        vm.setInsertType(0, 0, EffectType.DISTORTION)
        vm.learn(AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0))
        assertTrue(vm.midiControl(0, 20, 64))
    }

    @Test
    fun control_theKnobMovesItsEffect() {
        val before = params(0)
        vm.midiControl(0, 20, 127)
        assertNotEquals(before, params(0))
    }

    @Test
    fun control_theKnobFollowsItsEffectMovedDownTheChain() {
        vm.setInsertType(0, 1, EffectType.REVERB)
        vm.moveInsert(0, 0, 1)
        assertEquals("moved", EffectType.DISTORTION, vm.project.value.insertsOf(0)[1].effect)
        val reverb = params(0)
        val distortion = params(1)
        vm.midiControl(0, 20, 127)
        assertEquals("the other effect", reverb, params(0))
        assertNotEquals("its effect", distortion, params(1))
    }

    @Test
    fun theKnobOfAReplacedEffectLeavesTheNewOneAlone() {
        vm.setInsertType(0, 0, EffectType.REVERB)
        val before = params(0)
        vm.midiControl(0, 20, 127)
        assertEquals(before, params(0))
    }
}
