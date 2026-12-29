package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-88: a cut where the finger is on the zoomed wave. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t88OndeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    /** Where in the sound the last touch of the wave fell. */
    private var touchedAt = -1f

    /** « Découper » on two halves, the wave pinched [times] times around its middle, then touched at [x] of its width. */
    private fun cutsAfterATouch(times: Int, x: Float): List<Float> {
        val project = Project(drums = DrumPattern().withSample(0, PadSample("b.wav", "Boucle")))
        val info = SampleInfo(2.0, FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f })
        var cuts by mutableStateOf(listOf(0f, 0.5f))
        touchedAt = -1f
        compose.setContent {
            PocketStudioTheme {
                PadSoundCard(project, 0, PadSoundUi(mapOf("b.wav" to info), slicer = SlicerUi("b.wav", markers = cuts)),
                    RhythmActions(toggleSliceMarker = { at, width -> touchedAt = at; cuts = Slicer.toggle(cuts, at, Slicer.TOLERANCE * width) }))
            }
        }
        repeat(times) {
            compose.onNodeWithTag("slicer_wave").performTouchInput {
                pinch(Offset(centerX - 40f, centerY), Offset(20f, centerY), Offset(centerX + 40f, centerY), Offset(right - 20f, centerY))
            }
            compose.waitForIdle()
        }
        compose.onNodeWithTag("slicer_wave").performTouchInput { click(Offset(width * x, centerY)) }
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        return cuts
    }

    /** Zoomed on a cut, a touch a quarter of the screen beside it adds a cut there: the first one stays. */
    @Test
    fun zoomedInATouchBesideACutKeepsIt() {
        val cuts = cutsAfterATouch(times = 6, x = 0.75f)
        assertTrue("zoomed: $touchedAt", touchedAt > 0.5f && touchedAt < 0.6f)
        assertTrue("touched at $touchedAt, the cut a quarter of the screen away is gone: $cuts", 0.5f in cuts)
    }

    /** The same place of the wave, not zoomed. */
    @Test
    fun control_aTouchBesideACutAddsOne() {
        val cuts = cutsAfterATouch(times = 0, x = 0.75f)
        assertTrue("$cuts", 0.5f in cuts && cuts.size == 3)
    }
}
