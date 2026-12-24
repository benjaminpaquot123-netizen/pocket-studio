package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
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

/** C18T-63: a triplet over two pages opens its settings from either half. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t63GlisseTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun screen(at: Int, actions: RhythmActions = RhythmActions()) {
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(at to Hit(1f, repeats = 3, span = 2))) else DrumLane() }
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(drums = DrumPattern(steps = 32, lanes = lanes)), transport = TransportUi(selectedPad = 0), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = actions)
            }
        }
        compose.waitForIdle()
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    private fun hold(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
    }

    private fun page(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** A triplet from the last step of bar 1: its second half, on page 2, opens its settings. */
    @Test
    fun aTripletsSecondHalfOnTheNextPageOpensItsSettings() {
        screen(15)
        page("drum_page_1")
        hold("step_16")
        assertEquals("the settings, on the page shown", 1, count("roll_menu"))
    }

    /** … and no sheet opens by itself when the first page comes back. */
    @Test
    fun noSheetOpensByItselfWhenThePageComesBack() {
        screen(15)
        page("drum_page_1")
        hold("step_16")
        val there = count("roll_menu")
        if (there == 0) page("drum_page_0")
        assertEquals("a sheet opened with no touch on a cell", there, count("roll_menu"))
    }

    /** The bar turned under an open sheet: it closes, and stays closed when its bar comes back. */
    @Test
    fun aSheetClosesWithItsBarForGood() {
        screen(4)
        hold("step_4")
        assertEquals("the sheet opens", 1, count("roll_menu"))
        compose.onNodeWithTag("drum_page_1").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        compose.waitForIdle()
        assertEquals("the sheet leaves with its bar", 0, count("roll_menu"))
        page("drum_page_0")
        assertEquals("the sheet came back by itself", 0, count("roll_menu"))
    }

    /** The same triplet inside one page. */
    @Test
    fun control_aTripletsSecondHalfOnTheSamePageOpensItsSettings() {
        screen(17)
        page("drum_page_1")
        hold("step_18")
        assertEquals(1, count("roll_menu"))
    }
    /** The settings opened from the second half set the triplet itself. */
    @Test
    fun aTripletsSecondHalfOnTheNextPageSetsTheTriplet() {
        val set = mutableListOf<Int>()
        screen(15, RhythmActions(setHitVelocity = { step, _ -> set += step }))
        page("drum_page_1")
        hold("step_16")
        compose.onNodeWithTag("roll_force_2").performClick()
        compose.waitForIdle()
        assertEquals(listOf(15), set)
    }
}
