package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone « rythme »: what the grid, the pad's sound and the kit say. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18RythmeGrilleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { NativeEngine.sink = null }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    /** Two bars, « Force », hit 5 of bar 1 touched. */
    private fun forceOfHitFive() {
        val vm = vm()
        vm.session.edit { it.copy(drums = it.drums.copy(steps = 32)) }
        vm.selectPad(1)
        vm.toggleStep(4)
        vm.toggleStep(20)
        assertNotNull("bar 2's hit", vm.project.value.drums.lanes[1].hits[20])
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                RhythmScreen(p, t, { LiveUi() }, canUndo = true, canRedo = false, simple = false,
                    actions = RhythmActions(toggleStep = vm::toggleStep, setHitVelocity = vm::setHitVelocity, selectPad = vm::selectPad))
            }
        }
        compose.onNodeWithTag("velocity_tool").performScrollTo().performClick()
        compose.onNodeWithTag("step_4").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** Bar 2 shown: no slider left that changes a hit of bar 1. */
    @Test
    fun theForceOfAHitLeavesWithItsBar() {
        forceOfHitFive()
        compose.onNodeWithTag("drum_page_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithText("Force du coup 5", substring = true).assertCountEquals(0)
    }

    @Test
    fun control_theForceOfTheHitTouchedIsShown() {
        forceOfHitFive()
        compose.onAllNodesWithText("Force du coup 5", substring = true).assertCountEquals(1)
    }

    /** « Trap (808) », then « Classique »: the kit's name is no longer « Studio + 808 ». */
    @Test
    fun theClassicKitAfterTheTrapOneIsNamedClassic() {
        val vm = vm()
        vm.chooseKit("kit808:trap")
        vm.chooseKit("builtin:1")
        assertEquals("the kit", 1, vm.project.value.kitVersion)
        assertFalse(kitName(vm.project.value), "Studio" in kitName(vm.project.value))
    }

    @Test
    fun control_theClassicKitIsNamedClassic() {
        val vm = vm()
        vm.chooseKit("builtin:1")
        assertEquals("Classique", kitName(vm.project.value))
    }

    private fun pitched(pitch: Float) {
        val p = Project()
        val project = p.copy(drums = p.drums.withSample(0, PadSample("k.wav", "Kick", pitch = pitch)))
        compose.setContent {
            PocketStudioTheme { PadSoundCard(project, 0, PadSoundUi(mapOf("k.wav" to SampleInfo(1.0, FloatArray(64) { 0.5f }))), RhythmActions()) }
        }
        compose.onNodeWithTag("edit_sample").performClick()
        compose.waitForIdle()
    }

    /** One semitone up is written in the singular. */
    @Test
    fun oneSemitoneIsSingular() {
        pitched(1f)
        compose.onAllNodesWithText("+1 demi-tons", substring = true).assertCountEquals(0)
    }

    @Test
    fun control_twoSemitonesArePlural() {
        pitched(2f)
        compose.onAllNodesWithText("+2 demi-tons", substring = true).assertCountEquals(1)
    }
}
