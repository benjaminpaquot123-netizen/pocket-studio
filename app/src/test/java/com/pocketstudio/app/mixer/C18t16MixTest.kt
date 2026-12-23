package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « morceau »: the Mix's cards alone, the user's own touches. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class C18t16MixTest {
    @get:Rule val compose = createComposeRule()

    private val cutoff = AutoTarget(AutoTarget.VOLUME, 5)
    private val lanes = mutableStateOf(listOf(AutomationLane(cutoff, mode = AutomationLane.SONG)))

    private fun card() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(800.dp).verticalScroll(rememberScrollState())) {
                    AutomationCard(
                        AutomationUi(lanes.value, 16, songBars = 32, stepsPerBar = 16), List(16) { Channel() }, emptyList(),
                        AutomationActions(
                            setPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
                            setSongPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withSongPoint(u, v) else l } },
                            edit = { i, _, t -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
                        ),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun touch(x: Float, y: Float) {
        compose.onNodeWithTag("song_lane_${cutoff.pack()}").performScrollTo().performTouchInput { click(Offset(width * x, height * y)) }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    private fun tool(name: String) {
        compose.onNodeWithTag("auto_tool_${name}_0").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** « Ligne » touched once then left for another tool: back to « Ligne », the next touch is a new line's first one. */
    @Test
    fun aLineLeftHalfwayDoesNotEndAtTheNextTouch() {
        card()
        tool("line")
        touch(0.2f, 0.8f)
        tool("draw")
        tool("line")
        touch(0.8f, 0.2f)
        assertEquals("one touch drew a line", 0, lanes.value[0].songValues.count { it != null })
    }

    /** « Ligne » touched once, then « Zone »: the first touch in « Zone » does not fill up a zone. */
    @Test
    fun aLineLeftHalfwayIsNotAZonesFirstTouch() {
        card()
        tool("line")
        touch(0.2f, 0.8f)
        tool("zone")
        touch(0.8f, 0.2f)
        assertEquals("one touch filled a zone", 0, lanes.value[0].songValues.count { it != null })
    }

    /** The simple Mix's « Son » (mute): a muted track plays nothing, its meter stays down, as in the Mix Pro (CMA-69). */
    @Test
    fun aMutedTracksMeterStaysDownInTheSimpleMix() {
        val meters = FloatArray(NativeEngine.METERS).also { it[0] = 0.8f; it[1] = 0.8f }
        fun t(ch: Int, mute: Boolean) = com.pocketstudio.app.ui.SimpleTrack("t$ch", ch, "P", androidx.compose.ui.graphics.Color.Cyan, 0.5f, mute = mute, solo = false)
        compose.setContent {
            PocketStudioTheme {
                Box {
                    SimpleMixScreen(
                        SimpleMixUi("Projet", listOf(t(0, true), t(1, false), t(2, true)), emptyMap(), 0f, looping = false, listening = null, tip = null),
                        { meters }, { FloatArray(8) { -60f } }, SimpleMixActions(),
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(500)
        fun shot(tag: String) = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
        val still = shot("mix_fader_2")
        // The card's background is a gradient: one shade out of 255 apart from one strip to the next is no meter.
        fun apart(a: Int, b: Int) = listOf(16, 8, 0).any { kotlin.math.abs((a shr it and 0xFF) - (b shr it and 0xFF)) > 8 }
        fun diff(b: android.graphics.Bitmap): Int {
            var n = 0
            for (x in 0 until minOf(b.width, still.width)) for (y in 0 until minOf(b.height, still.height)) if (apart(b.getPixel(x, y), still.getPixel(x, y))) n++
            return n
        }
        assertTrue("control: a track that plays shows its level", diff(shot("mix_fader_1")) > 0)
        assertEquals("a muted track shows a level", 0, diff(shot("mix_fader_0")))
    }
}
