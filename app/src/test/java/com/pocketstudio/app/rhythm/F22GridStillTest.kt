package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F22 (RYTHME 1): the step grid stays under the finger.
 * - SONS-19: « Quand je joue un pad pendant la lecture, la grille ne bouge pas sous mon doigt. »
 * - TUTOA-53: « Quand je touche une case de la 2e rangée, la grille ne saute pas et j'allume bien cette case. »
 * - SONS-22: « Quand je choisis la caisse, la grille des pas reste en place et visible au-dessus du Guide. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class F22GridStillTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun shown(step: Int) = compose.onAllNodesWithTag("step_$step", useUnmergedTree = true).fetchSemanticsNodes().size

    private fun barShown() = if (shown(0) > 0) 0 else if (shown(16) > 0) 1 else -1

    private fun twoBars() = Project(drums = DrumPattern(steps = 32, lanes = List(DrumPattern().lanes.size) { DrumLane() }))

    @Test
    fun sons19PadPlayedWhilePlayingHoldsTheBar() {
        var now by mutableIntStateOf(4)
        var selected by mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = twoBars(), transport = TransportUi(playing = true, selectedPad = selected), live = { LiveUi(currentStep = now) },
                    canUndo = false, canRedo = false, actions = RhythmActions(hitPad = { selected = it }))
            }
        }
        compose.waitForIdle()
        assertEquals("playing, « Suivre » on: the bar of the playhead", 0, barShown())
        val top = compose.onNodeWithTag("step_cells").getBoundsInRoot().top
        compose.onNodeWithTag("pad_1").performClick()
        compose.waitForIdle()
        now = 20
        compose.waitForIdle()
        assertEquals("a pad played: the grid keeps its bar under the finger", 0, barShown())
        assertEquals("a pad played: the grid stays where it was", top, compose.onNodeWithTag("step_cells").getBoundsInRoot().top)
    }

    @Test
    fun tutoa53SecondRowCellLights() {
        TutoHints.active = true
        TutoHints.step = "hat_do"
        TutoHints.cells = 2 to setOf(8, 10, 12, 14)
        val toggled = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = twoBars(), transport = TransportUi(selectedPad = 2), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = RhythmActions(toggleStep = { toggled += it }))
            }
        }
        compose.waitForIdle()
        val cells = compose.onNodeWithTag("step_cells").getBoundsInRoot()
        val first = compose.onNodeWithTag("step_0", useUnmergedTree = true).getBoundsInRoot()
        val second = compose.onNodeWithTag("step_8", useUnmergedTree = true).getBoundsInRoot()
        // A touch just inside the top edge of the 2e rangée's first cell (the seat's touch, 3 px under the gap).
        compose.onNodeWithTag("step_cells").performTouchInput {
            val y = (second.top - cells.top).toPx() + 2.dp.toPx()
            click(Offset((first.left - cells.left).toPx() + 4.dp.toPx(), y))
        }
        compose.waitForIdle()
        assertEquals("the cell touched on the 2e rangée lights, never one of the first row", listOf(8), toggled)
        assertEquals("the grid did not jump", cells.top, compose.onNodeWithTag("step_cells").getBoundsInRoot().top)
    }

    @Test
    fun tutoa53TouchInTheGapLightsNoFirstRowCell() {
        val toggled = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = twoBars(), transport = TransportUi(selectedPad = 2), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = RhythmActions(toggleStep = { toggled += it }))
            }
        }
        compose.waitForIdle()
        val cells = compose.onNodeWithTag("step_cells").getBoundsInRoot()
        val first = compose.onNodeWithTag("step_0", useUnmergedTree = true).getBoundsInRoot()
        val second = compose.onNodeWithTag("step_8", useUnmergedTree = true).getBoundsInRoot()
        // Between the rows, nearer the 2e rangée: a cell of the first row never takes it.
        compose.onNodeWithTag("step_cells").performTouchInput {
            val y = ((first.bottom + second.top) / 2 - cells.top).toPx() + 1.dp.toPx()
            click(Offset((first.left - cells.left).toPx() + 4.dp.toPx(), y))
        }
        compose.waitForIdle()
        assertEquals("a touch nearer the 2e rangée never lights the first row", true, 0 !in toggled)
    }

    @Test
    fun sons22ChoosingTheSnareKeepsTheGrid() {
        var selected by mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = twoBars(), transport = TransportUi(selectedPad = selected), live = { LiveUi() }, simple = true,
                    canUndo = false, canRedo = false, actions = RhythmActions(hitPad = { selected = it }, selectPad = { selected = it }))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("drum_page_1").performClick()
        compose.waitForIdle()
        val top = compose.onNodeWithTag("step_cells").getBoundsInRoot().top
        compose.onNodeWithTag("pad_1").performClick()
        compose.waitForIdle()
        assertEquals("the snare chosen", 1, selected)
        assertEquals("the grid keeps its bar", 1, barShown())
        assertEquals("the grid stays in place", top, compose.onNodeWithTag("step_cells").getBoundsInRoot().top)
    }
}
