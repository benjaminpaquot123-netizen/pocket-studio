package com.pocketstudio.app.rvm

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.rhythm.AllPadsGrid
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * AC-7 (tour 14 acidcore, gêne 7): « En glissant sur une rangée, j'allume toutes les cases parcourues » in
 * « Tous les pads ». REV-227: every cell of that grid has a name (its pad, its step).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RvmAllPadsGridTest {
    @get:Rule
    val compose = createComposeRule()

    private fun project(): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[3] = DrumLane(hits = mapOf(1 to Hit(1f)))
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    private val calls = mutableListOf<String>()

    private fun show() {
        val actions = RhythmActions(
            selectPad = { calls += "pad $it" },
            paintStep = { step, on -> calls += "paint $step $on" },
            paintEnd = { calls += "end" },
            toggleHit = { lane, step -> calls += "toggle $lane $step" },
        )
        compose.setContent { PocketStudioTheme { AllPadsGrid(project(), 0, -1, actions) } }
    }

    @Test
    fun aFingerDrawnAlongARowLightsEveryCellCrossed() {
        show()
        compose.onNodeWithTag("all_pads_cells_2").performTouchInput {
            val y = centerY
            val cell = width / 16f
            down(Offset(cell * 0.5f, y))
            for (i in 1..30) moveTo(Offset(cell * (0.5f + 3f * i / 30f), y))
            up()
        }
        compose.waitForIdle()
        assertEquals("pad 2", calls.first())
        assertEquals((0..3).map { "paint $it true" }, calls.filter { it.startsWith("paint") })
        assertEquals("end", calls.last())
        assertTrue(calls.none { it.startsWith("toggle") })
    }

    @Test
    fun aStrokeFromALitCellErases() {
        show()
        compose.onNodeWithTag("all_pads_cells_3").performTouchInput {
            val y = centerY
            val cell = width / 16f
            down(Offset(cell * 1.5f, y))
            for (i in 1..30) moveTo(Offset(cell * (1.5f + 2f * i / 30f), y))
            up()
        }
        compose.waitForIdle()
        assertEquals((1..3).map { "paint $it false" }, calls.filter { it.startsWith("paint") })
    }

    @Test
    fun aTapStillTogglesOneCell() {
        show()
        compose.onNodeWithTag("cell_2_5").performClick()
        compose.waitForIdle()
        assertEquals(listOf("toggle 2 5"), calls)
    }

    @Test
    fun everyCellHasAName() {
        show()
        val cells = compose.onAllNodes(SemanticsMatcher("cell") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("cell_") == true }).fetchSemanticsNodes()
        assertEquals(DrumPattern().lanes.size * 16, cells.size)
        assertTrue(cells.all { n -> n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty().isNotBlank() })
    }
}
