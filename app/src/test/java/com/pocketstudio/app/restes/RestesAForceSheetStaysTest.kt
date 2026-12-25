package com.pocketstudio.app.restes

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * T14 N4 and N25: « La fiche Golpe (force) reste ouverte jusqu'à mon choix ». A long press on an empty cell puts the hit
 * and opens its sheet; the tutorial ticking its step for that very hit closed the sheet at once (the next touch fell on
 * « ? »). A tick while the sheet was already open (the user's « Étape suivante ») still closes it (lot « tuto 4 »).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class RestesAForceSheetStaysTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() { TutoHints.ticked = 0 }

    @Test
    fun theStepTickedByTheLongPressLeavesTheForceSheetOpen() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.selectPad(4)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                RhythmScreen(
                    p, t, { LiveUi() }, canUndo = true, canRedo = false,
                    actions = RhythmActions(
                        toggleStep = vm::toggleStep,
                        // The tutorial sees the hit put and ticks its step, as on the phone.
                        cycleVelocity = { vm.cycleVelocity(it); TutoHints.ticked++ },
                        setHitVelocity = vm::setHitVelocity, selectPad = vm::selectPad, setRoll = vm::setRoll,
                    ),
                )
            }
        }
        compose.onNodeWithTag("step_14").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("no hit put", vm.project.value.drums.lanes[4].hits[14] != null)
        assertTrue("the force sheet closed by itself when the step was ticked",
            compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("roll_force_2").performTouchInput { click() }
        compose.waitForIdle()
        assertTrue("« Doux » not set", vm.project.value.drums.lanes[4].hits[14]!!.velocity < 0.3f)
        // A later tick (« Étape suivante ») still closes the sheet.
        compose.runOnIdle { TutoHints.ticked++ }
        compose.waitForIdle()
        assertTrue("a later tick left the sheet open", compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isEmpty())
    }
}
