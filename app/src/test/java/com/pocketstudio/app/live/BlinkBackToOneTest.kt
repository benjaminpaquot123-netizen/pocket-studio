package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L01, REV-274 (docs/REVIEW.md): nothing tested in Compose that a blink, once stopped, is back at 1. Compose tests
 * freeze infinite animations only while the clock advances by itself; with a hand-driven clock the blink runs here.
 * A brick armed for the next line blinks its border down; the animations are then turned off while it still waits:
 * the blink stops, and the border stays drawn, at full colour, not at the low the blink stopped on.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class BlinkBackToOneTest {
    @get:Rule val compose = createComposeRule()

    /** The brick's border (orange, the app's accent): the red of a pixel on its left edge, half way down. */
    private fun border(): Float {
        val img = compose.onNodeWithTag("live_row_1").captureToImage().toPixelMap()
        return img[1, img.height / 2].red
    }

    private fun frames(n: Int) = repeat(n) { compose.mainClock.advanceTimeByFrame() }

    @Test
    fun aStoppedBlinkIsBackAtOneWhereItIsStillDrawn() {
        compose.mainClock.autoAdvance = false
        val project = Project(
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(1, 4))), scene = 0,
        ).sanitized()
        val armed = LiveState.on(0).armed(LiveSlots.ALL, 1)
        var reduced by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(project, armed, clock = 3, playing = true, reducedMotion = reduced), LiveActions()) }
        }
        frames(3)
        val full = border()
        // 450 ms each way: about 28 frames (16 ms) into it, the border is near its low (35 %).
        frames(26)
        val low = border()
        assertTrue("the armed brick's border blinks down: full $full, low $low", low < full - 0.2f)
        reduced = true
        frames(3)
        val still = border()
        assertTrue("the blink stopped, the brick still waits at full colour (full $full, low $low, now $still)", still > full - 0.05f)
    }
}
