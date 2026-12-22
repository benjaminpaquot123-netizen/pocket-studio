package com.pocketstudio.app.rhythm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.engine.Preset
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.InstrumentChoice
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

/** CHERCHE-18, zone « rythme »: what the grid of all the pads and the instrument list show when the bar or the track changes. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmePageTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private var now by mutableStateOf(0)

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

    /** « Tous les pads » open on bar 1, the music playing. */
    private fun allPads() {
        twoBarsPlaying()
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cell_2_5").performScrollTo()
        assertEquals("bar 1 is shown", 1, count("cell_2_5"))
    }

    @Test
    fun control_theGridFollowsTheMusicUntilItIsTouched() {
        allPads()
        now = 20
        compose.waitForIdle()
        assertEquals("bar 2 is shown", 1, count("cell_2_21"))
    }

    /** As the grid of one pad does (« painted cells keep their bar in sight »). */
    @Test
    fun aCellTouchedAmongAllThePadsHoldsItsBar() {
        allPads()
        compose.onNodeWithTag("cell_2_5").performClick()
        now = 20
        compose.waitForIdle()
        assertEquals("the page turned under the finger", 1, count("cell_2_5"))
    }

    private var current by mutableStateOf(InstrumentChoice(0, 0, "Piano", "generaluser"))

    private fun library() {
        val presets = listOf(Preset(0, 0, 0, "Piano"), Preset(1, 0, 40, "Violon"))
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { InstrumentPanel(InstrumentUi(LibraryState.Ready(presets), current)) } } }
        compose.waitForIdle()
    }

    @Test
    fun control_theListOpensOnTheTracksOwnFamily() {
        current = InstrumentChoice(0, 40, "Violon", "generaluser")
        library()
        assertEquals(1, count("preset_0_40"))
    }

    @Test
    fun theListShowsTheInstrumentOfTheTrackShown() {
        library()
        assertEquals(1, count("preset_0_0"))
        current = InstrumentChoice(0, 40, "Violon", "generaluser")
        compose.waitForIdle()
        assertEquals("the other track's violin is not in the list shown", 1, count("preset_0_40"))
    }
}
