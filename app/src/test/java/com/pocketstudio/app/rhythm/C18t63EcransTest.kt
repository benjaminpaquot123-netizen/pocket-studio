package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-63: the bar held, and what « Tous les pads » says and lights. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t63EcransTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun pads(change: (DrumLane) -> DrumLane): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = change(lanes[1])
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    private fun config(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config

    /** « Tous les pads »: a cell a triplet covers is not said empty. */
    @Test
    fun allPadsDoesNotSayATripletsCellEmpty() {
        val p = pads { it.copy(hits = mapOf(4 to Hit(1f, repeats = 3, span = 2))) }
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        assertEquals("covered", 4, p.drums.lanes[1].covering(5))
        assertFalse(config("cell_1_5").getOrNull(SemanticsProperties.StateDescription) == tr("vide"))
    }


    private var now by mutableStateOf(4)

    /** Two bars playing, « Suivre » on, a hit on the first step of each. */
    private fun twoBarsPlaying() {
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(0 to Hit(), 16 to Hit())) else DrumLane() }
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(drums = DrumPattern(steps = 32, lanes = lanes)), transport = TransportUi(playing = true, selectedPad = 0),
                    live = { LiveUi(currentStep = now) }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /** A hit's settings opened while the music plays stay open when the playhead enters the next bar. */
    @Test
    fun aHitsSettingsStayOpenWhileTheMusicPlays() {
        twoBarsPlaying()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals("the sheet opens", 1, count("roll_menu"))
        now = 20
        compose.waitForIdle()
        assertEquals("the sheet closed by itself", 1, count("roll_menu"))
    }

    /** « Force »: the bar touched stays under the finger, as with the other tools. */
    @Test
    fun theForceToolHoldsTheBarTouched() {
        twoBarsPlaying()
        compose.onNodeWithText(tr("Force")).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { click() }
        now = 20
        compose.waitForIdle()
        assertEquals("the page turned under the finger", 1, count("step_0"))
    }

    /** An ordinary touch on a cell holds its bar. */
    @Test
    fun control_aCellTouchedHoldsItsBar() {
        twoBarsPlaying()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { click() }
        now = 20
        compose.waitForIdle()
        assertEquals(1, count("step_0"))
    }
    /** The bright pixels of « Tous les pads » with the playhead at [step]. */
    private fun allPadsPixels(p: Project, step: Int): IntArray {
        shownStep = step
        compose.waitForIdle()
        val b = compose.onNodeWithTag("cell_1_8").captureToImage().asAndroidBitmap().copy(android.graphics.Bitmap.Config.ARGB_8888, false)
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }

    private var shownStep by mutableStateOf(-1)

    private fun lights(p: Project): Boolean {
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, shownStep, RhythmActions()) } }
        val dark = allPadsPixels(p, -1)
        return !dark.contentEquals(allPadsPixels(p, 8))
    }

    /** « Tous les pads »: a cell past a pad's own 6-step loop never sounds, so it never lights. */
    @Test
    fun allPadsDoesNotLightACellPastThePadsOwnLoop() {
        assertFalse(lights(pads { it.copy(hits = mapOf(8 to Hit(1f)), length = 6) }))
    }

    /** Control: the same hit on a pad of the full length lights. */
    @Test
    fun control_allPadsLightsTheCellThatSounds() {
        assertTrue(lights(pads { it.copy(hits = mapOf(8 to Hit(1f))) }))
    }

    /** The second cell of a triplet is heard too: it lights, as on the pad's own grid. */
    @Test
    fun allPadsLightsTheSecondCellOfATriplet() {
        assertTrue(lights(pads { it.copy(hits = mapOf(7 to Hit(1f, repeats = 3, span = 2))) }))
    }

    private var live by mutableStateOf(LiveUi())

    /** A pad on its own 6-step loop lights the cell it really plays, whatever the bar's own playhead. */
    @Test
    fun allPadsLightsTheCellThePadsOwnLoopPlays() {
        val p = pads { it.copy(hits = mapOf(2 to Hit(1f)), length = 6) }
        compose.setContent {
            PocketStudioTheme { RhythmScreen(p, TransportUi(playing = true, selectedPad = 0), { live }, canUndo = false, canRedo = false, actions = RhythmActions()) }
        }
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        fun shot(step: Int): IntArray {
            live = LiveUi(currentStep = step, absoluteStep = step)
            compose.waitForIdle()
            val b = compose.onNodeWithTag("cell_1_2").performScrollTo().captureToImage().asAndroidBitmap().copy(android.graphics.Bitmap.Config.ARGB_8888, false)
            return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
        }
        val dark = shot(9)
        assertFalse("step 9 is the pad's third step", dark.contentEquals(shot(8)))
    }
}
