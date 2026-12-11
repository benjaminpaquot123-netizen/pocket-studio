package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RYTHME-3, SONS-18: « Quand je glisse le doigt sur la grille des pas, les cases se remplissent, et le lecteur
 * d'écran dit le nom et l'état de chaque case. » (tour 1: « grille tous les pads, touchable sans nom »).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Rythme3Sons18Test {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun project(): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = DrumLane(hits = mapOf(4 to Hit(1f)))
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    private fun said(tag: String): Pair<String, String?> {
        val c = compose.onNodeWithTag(tag).fetchSemanticsNode().config
        return c.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ") to
            c.getOrNull(SemanticsProperties.StateDescription)
    }

    @Test
    fun allPadsCellsSayTheirPadAndTheirState() {
        compose.setContent { PocketStudioTheme { AllPadsGrid(project(), 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        val (emptyName, emptyState) = said("cell_1_0")
        assertTrue(emptyName, DrumKitInfo.names[1] in emptyName)
        assertEquals(tr("vide"), emptyState)
        val (hitName, hitState) = said("cell_1_4")
        assertTrue(hitName, DrumKitInfo.names[1] in hitName && tr("Pas %d", 5) in hitName)
        assertEquals(stepState(Hit(1f)), hitState)
    }

    @Test
    fun allPadsSwipeFillsTheCells() {
        val painted = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme { AllPadsGrid(project(), 0, -1, RhythmActions(paintStep = { s, on -> if (on) painted += s })) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("all_pads_cells_2").performTouchInput { swipeRight(left + 2f, right - 2f, 400L) }
        compose.waitForIdle()
        assertTrue("cells painted: $painted", painted.distinct().size >= 8)
    }

    @Test
    fun padGridCellsSayTheirPadAndTheirState() {
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project(), transport = TransportUi(selectedPad = 1), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
        val (emptyName, emptyState) = said("step_0")
        assertTrue(emptyName, DrumKitInfo.names[1] in emptyName && tr("Pas %d", 1) in emptyName)
        assertEquals(tr("vide"), emptyState)
        val (hitName, hitState) = said("step_4")
        assertTrue(hitName, DrumKitInfo.names[1] in hitName && tr("Pas %d", 5) in hitName)
        assertEquals(stepState(Hit(1f)), hitState)
    }

    @Test
    fun padGridSwipeFillsTheCells() {
        val painted = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project(), transport = TransportUi(selectedPad = 2), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = RhythmActions(paintStep = { s, on -> if (on) painted += s }))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performTouchInput { swipeRight(centerX, centerX + 6 * width, 400L) }
        compose.waitForIdle()
        assertTrue("cells painted: $painted", painted.distinct().size >= 4)
    }
}
