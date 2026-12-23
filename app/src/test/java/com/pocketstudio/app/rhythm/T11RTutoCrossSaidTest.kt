package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R, N3 (PLAN:162, « Aucune case barrée sans explication dans la grille du tuto »): a step asking for
 * dotted cells and taking a hit away on the same pad drew the cross with only « Encore 2 cases en pointillé ici »
 * over the grid; « Tous les pads » drew its crosses with no line at all. Each cross shown is now said.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@com.pocketstudio.app.GardeTransverse
class T11RTutoCrossSaidTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        TutoHints.active = false
        TutoHints.cells = null
        TutoHints.erase = null
        I18n.lang = Lang.FR
    }

    private fun project(): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = DrumLane(hits = mapOf(4 to Hit(1f), 12 to Hit(1f)))
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    private fun crossesShown() = compose.onAllNodesWithTag("tuto_erase", useUnmergedTree = true).fetchSemanticsNodes().size

    private fun said() = compose.onAllNodesWithText("barré", substring = true, useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun aCrossBesideDottedCellsOnTheSamePadIsSaid() {
        TutoHints.active = true
        TutoHints.cells = 1 to setOf(0, 8)
        TutoHints.erase = mapOf(1 to setOf(12))
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project(), transport = TransportUi(selectedPad = 1), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
        assertTrue("the cross is drawn", crossesShown() >= 1)
        assertTrue("the cross is said over the grid", said() >= 1)
    }

    @Test
    fun theCrossesOnAllThePadsAreSaid() {
        TutoHints.active = true
        TutoHints.cells = 2 to setOf(0, 8)
        TutoHints.erase = mapOf(1 to setOf(12))
        compose.setContent { PocketStudioTheme { AllPadsGrid(project(), 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        assertTrue("the cross is drawn", crossesShown() >= 1)
        assertTrue("the cross is said over all the pads", said() >= 1)
    }
}
