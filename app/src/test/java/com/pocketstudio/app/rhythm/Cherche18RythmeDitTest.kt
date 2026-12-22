package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the pad's tools over hits it does not show, and what the screen reader is told of steps and pads. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeDitTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun open(l: DrumLane, more: (Project) -> Project = { it }) = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 0) l else DrumLane() }
            RhythmScreen(project = more(Project(drums = DrumPattern(steps = 16, lanes = lanes))), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    /** « 2 mesures » brought back to one: the pad's only hit is in the bar no longer shown. */
    @Test
    fun anEmptyLookingGridHasNothingToErase() {
        open(DrumLane(hits = mapOf(20 to Hit())))
        compose.onNodeWithTag("clear_pad").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun anEmptyLookingGridHasNothingToShift() {
        open(DrumLane(hits = mapOf(20 to Hit())))
        compose.onNodeWithTag("rotate_right").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun control_aHitShownCanBeErased() {
        open(DrumLane(hits = mapOf(4 to Hit())))
        compose.onNodeWithTag("clear_pad").performScrollTo().assertIsEnabled()
    }

    private fun said(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** « Ce pad boucle sur » 8 steps: the hit of step 13, dimmed on screen, is never played. */
    @Test
    fun aStepPastThePadsLoopIsNotSaidLikeOneThatPlays() {
        open(DrumLane(hits = mapOf(4 to Hit(), 12 to Hit()), length = 8))
        assertNotEquals("said the same", said("step_4"), said("step_12"))
    }

    @Test
    fun control_twoStepsThatPlayAreSaidTheSame() {
        open(DrumLane(hits = mapOf(4 to Hit(), 12 to Hit())))
        assertEquals(said("step_4"), said("step_12"))
    }

    @Test
    fun thePadChosenIsSaid() {
        open(DrumLane())
        compose.onNodeWithTag("pad_0").assertIsSelected()
    }

    @Test
    fun aMutedPadIsSaid() {
        open(DrumLane()) { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == Mixer.padChannel(3)) c.copy(mute = true) else c })) }
        assertNotEquals("said like a pad that plays", said("pad_4"), said("pad_3"))
    }
}
