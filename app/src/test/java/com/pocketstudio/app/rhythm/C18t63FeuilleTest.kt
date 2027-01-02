package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.switchScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-63: a hit's sheet sets the hit it was opened on, and no other. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t63FeuilleTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private var pad by mutableStateOf(0)
    private var project by mutableStateOf(Project())

    private fun drums(vararg hits: Pair<Int, Hit>) =
        DrumPattern(steps = 16, lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(*hits)) else DrumLane() })

    /** Part A (a full hit on step 1) shown and playing; part B holds [other]. */
    private fun playing(other: DrumPattern) {
        project = Project(drums = drums(0 to Hit(1f))).switchScene(1).copy(drums = other).switchScene(0)
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project, transport = TransportUi(playing = true, selectedPad = pad), live = { LiveUi(currentStep = 4) },
                    canUndo = false, canRedo = false,
                    actions = RhythmActions(setHitVelocity = { step, v ->
                        val lanes = project.drums.lanes.toMutableList()
                        lanes[0] = lanes[0].copy(hits = lanes[0].hits + (step to lanes[0].hits.getValue(step).copy(velocity = v)))
                        project = project.copy(drums = project.drums.copy(lanes = lanes))
                    }))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals("the sheet opens", 1, sheets())
    }

    private fun sheets() = compose.onAllNodesWithTag("roll_menu", useUnmergedTree = true).fetchSemanticsNodes().size

    private fun goTo(scene: Int) {
        project = project.switchScene(scene)
        compose.waitForIdle()
    }

    /** « Doux » in the sheet, when it is still there. */
    private fun soft() {
        if (sheets() == 0) return
        compose.onNodeWithTag("roll_force_2").performClick()
        compose.waitForIdle()
    }

    private fun forceOf(scene: Int) = project.switchScene(scene).drums.lanes[0].hits.getValue(0).velocity

    @Test
    fun theSheetNeverSetsTheHitOfAnotherPart() {
        playing(drums(0 to Hit(0.5f)))
        goTo(1)
        soft()
        assertEquals("the hit of the part that came", 0.5f, forceOf(1), 0.001f)
    }

    @Test
    fun theSheetDoesNotOpenAgainByItself() {
        playing(drums(4 to Hit(1f)))
        goTo(1)
        val gone = sheets() == 0
        goTo(0)
        assertEquals("closed by the part that came, then opened again by itself", false, gone && sheets() == 1)
    }

    /** Control: the part stays, the sheet sets its hit. */
    @Test
    fun control_theSheetSetsItsHit() {
        playing(drums(0 to Hit(0.5f)))
        soft()
        assertEquals(0.2f, forceOf(0), 0.001f)
        assertEquals(0.5f, forceOf(1), 0.001f)
    }
    /** Another pad chosen: its hit on the same step is not the one the sheet was opened on. */
    @Test
    fun theSheetClosesWithItsPad() {
        playing(drums())
        pad = 1
        compose.waitForIdle()
        assertEquals("the sheet of another pad", 0, sheets())
        pad = 0
        compose.waitForIdle()
        assertEquals("opened again by itself", 0, sheets())
    }

    /** A long press on an empty cell whose hit was not taken: no sheet later, when a touch puts one there. */
    @Test
    fun aSheetWhoseHitNeverCameDoesNotOpenLater() {
        playing(drums())
        compose.onNodeWithTag("roll_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_3").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        project = project.copy(drums = drums(0 to Hit(1f), 3 to Hit(1f)))
        compose.waitForIdle()
        assertEquals("opened by itself", 0, sheets())
    }
}
