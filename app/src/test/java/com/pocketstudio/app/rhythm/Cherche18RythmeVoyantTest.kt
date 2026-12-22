package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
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

/** CHERCHE-18, zone « rythme »: the pad's small light (« this pad has hits ») on a pad looping on its own. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeVoyantTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private var lane by mutableStateOf(DrumLane())

    /** The colour at the centre of pad 3's light, with [l] on it. */
    private fun light(l: DrumLane): Int {
        lane = l
        compose.waitForIdle()
        val shot = compose.onNodeWithTag("pad_3").captureToImage().asAndroidBitmap()
        val at = (10.5f * compose.density.density).toInt()
        return shot.getPixel(shot.width - at, at)
    }

    private fun open() = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 3) lane else DrumLane() }
            RhythmScreen(project = Project(drums = DrumPattern(steps = 16, lanes = lanes)), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    /** One hit on step 13, « Ce pad boucle sur » 12 steps: never heard, so no light. */
    @Test
    fun aPadWhoseOnlyHitIsPastItsLoopHasNoLight() {
        open()
        val dark = light(DrumLane())
        assertEquals("the light is on for a pad that never sounds", dark, light(DrumLane(hits = mapOf(12 to Hit()), length = 12)))
    }

    /** The loop shortened to 16 steps after the pad got its own 24: its hit on step 21 still sounds. */
    @Test
    fun aPadStillHeardPastTheShortenedLoopKeepsItsLight() {
        open()
        val dark = light(DrumLane())
        assertNotEquals("no light on a pad that sounds", dark, light(DrumLane(hits = mapOf(20 to Hit()), length = 24)))
    }

    /** Control: a hit inside the pad's own loop lights it. */
    @Test
    fun control_aHitInsideTheLoopLightsIt() {
        open()
        val dark = light(DrumLane())
        assertNotEquals(dark, light(DrumLane(hits = mapOf(0 to Hit()), length = 12)))
    }
}
