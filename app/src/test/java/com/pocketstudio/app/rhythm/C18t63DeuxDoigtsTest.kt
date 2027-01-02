package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** C18T-63: two fingers on two rows of « Tous les pads ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t63DeuxDoigtsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        return RhythmViewModel(app).also { v ->
            v.session.edit { it.copy(drums = DrumPattern(steps = 16, lanes = List(DrumPattern().lanes.size) { DrumLane() })) }
        }
    }

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    // --- « Tous les pads »: a finger on each of two rows

    private fun paintTwoRows(together: Boolean, goesOn: Boolean = false): RhythmViewModel {
        val vm = vm()
        val actions = RhythmActions(selectPad = vm::selectPad, paintStep = vm::paintStep, paintEnd = vm::paintEnd)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                Box(Modifier.fillMaxSize().testTag("root")) { AllPadsGrid(p, 0, -1, actions) }
            }
        }
        val a = bounds("all_pads_cells_0")
        val b = bounds("all_pads_cells_3")
        fun at(r: Rect, col: Float) = Offset(r.left + r.width / 16f * (col + 0.5f), r.center.y)
        compose.onNodeWithTag("root").performTouchInput {
            if (together) {
                down(0, at(a, 0f))
                for (i in 1..10) moveTo(0, at(a, 1.0f * i / 10f))
                down(1, at(b, 8f))
                for (i in 1..10) moveTo(1, at(b, 8f + 1.0f * i / 10f))
                for (i in 1..10) moveTo(0, at(a, 1f + 2f * i / 10f))
                up(1)
                if (goesOn) for (i in 1..10) moveTo(0, at(a, 3f + 1.0f * i / 10f))
                up(0)
            } else {
                down(0, at(a, 0f))
                for (i in 1..30) moveTo(0, at(a, 3f * i / 30f))
                up(0)
                down(1, at(b, 8f))
                for (i in 1..10) moveTo(1, at(b, 8f + 1.0f * i / 10f))
                up(1)
            }
        }
        compose.waitForIdle()
        return vm
    }

    private fun RhythmViewModel.cells(lane: Int) = project.value.drums.lanes[lane].hits.keys.sorted()

    @Test
    fun twoFingersOnTwoRowsEachPaintTheirOwn() {
        val vm = paintTwoRows(together = true)
        assertEquals("row 0 and row 3", listOf(0, 1, 2, 3) to listOf(8, 9), vm.cells(0) to vm.cells(3))
    }

    @Test
    fun control_oneFingerAfterTheOtherPaintBothRows() {
        val vm = paintTwoRows(together = false)
        assertEquals("row 0 and row 3", listOf(0, 1, 2, 3) to listOf(8, 9), vm.cells(0) to vm.cells(3))
    }

    /** The two rows are one gesture, even when a finger goes on alone: one « Annuler » takes back all of it. */
    @Test
    fun twoFingersTogetherAreUndoneAtOnce() {
        val vm = paintTwoRows(together = true, goesOn = true)
        assertEquals("row 3", listOf(8, 9), vm.cells(3).filter { it >= 8 })
        vm.session.undo()
        assertEquals("nothing left, nothing half undone", emptyList<Int>() to emptyList<Int>(), vm.cells(0) to vm.cells(3))
    }
}
