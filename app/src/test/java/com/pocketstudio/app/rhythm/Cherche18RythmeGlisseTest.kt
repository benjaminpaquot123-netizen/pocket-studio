package com.pocketstudio.app.rhythm

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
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

/** CHERCHE-18, zone « rythme »: the wave under the finger, a triplet over two pages, the Mode simple's kit. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeGlisseTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private val page = ScrollState(0)

    private fun wave() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(400.dp).verticalScroll(page)) {
                    Waveform(FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f }, Color.Cyan)
                    Spacer(Modifier.fillMaxWidth().height(200.dp).testTag("beside"))
                    Spacer(Modifier.height(1500.dp))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun SemanticsNodeInteraction.swipeUp() {
        performTouchInput { swipe(Offset(centerX, bottom - 5f), Offset(centerX, bottom - 85f), durationMillis = 300) }
        compose.waitForIdle()
    }

    /** A finger that slides up from the wave moves the page. */
    @Test
    fun aSwipeStartingOnTheWaveScrollsThePage() {
        wave()
        compose.onNodeWithTag("waveform").swipeUp()
        assertTrue("the page moved by ${page.value}", page.value > 0)
    }

    /** The same slide beside the wave. */
    @Test
    fun control_aSwipeBesideTheWaveScrollsThePage() {
        wave()
        compose.onNodeWithTag("beside").swipeUp()
        assertTrue("the page moved by ${page.value}", page.value > 0)
    }

    private fun screen(at: Int, simple: Boolean = false, task: SampleTask = SampleTask.Idle) {
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(at to Hit(1f, repeats = 3, span = 2))) else DrumLane() }
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(drums = DrumPattern(steps = 32, lanes = lanes)), transport = TransportUi(selectedPad = 0), live = { LiveUi() },
                    canUndo = false, canRedo = false, actions = RhythmActions(), padSound = PadSoundUi(task = task), simple = simple)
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

    /** The same triplet inside one page. */
    @Test
    fun control_aTripletsSecondHalfOnTheSamePageOpensItsSettings() {
        screen(17)
        page("drum_page_1")
        hold("step_18")
        assertEquals(1, count("roll_menu"))
    }

    private fun said(text: String) = compose.onAllNodesWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNodes().size

    /** Mode simple: a kit that could not be read says so, as the other mode does. */
    @Test
    fun theModeSimpleSaysAKitCouldNotBeRead() {
        screen(0, simple = true, task = SampleTask.Failed("Ce pack illisible."))
        assertTrue("said on the screen", said("Ce pack illisible.") > 0)
    }

    /** Mode simple: a kit on its way says so. */
    @Test
    fun theModeSimpleSaysAKitIsOnItsWay() {
        screen(0, simple = true, task = SampleTask.Busy("Kit Essai…"))
        assertTrue("said on the screen", said("Kit Essai…") > 0)
    }

    @Test
    fun control_theOtherModeSaysBoth() {
        screen(0, task = SampleTask.Failed("Ce pack illisible."))
        assertTrue(said("Ce pack illisible.") > 0)
    }
}
