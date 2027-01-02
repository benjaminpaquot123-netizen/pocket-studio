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
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-63: the sliders of the hit touched leave with its bar. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class C18t63GrilleTest {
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

    /** Back on bar 1: the slider does not come back by itself. */
    @Test
    fun theForceOfAHitDoesNotComeBackByItself() {
        forceOfHitFive()
        compose.onNodeWithTag("drum_page_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("drum_page_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_4").assertExists()
        compose.onAllNodesWithText("Force du coup 5", substring = true).assertCountEquals(0)
    }

    @Test
    fun control_theForceOfTheHitTouchedIsShown() {
        forceOfHitFive()
        compose.onAllNodesWithText("Force du coup 5", substring = true).assertCountEquals(1)
    }
}
