package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * LOT-D-7: ten fingers somewhere else than Pad Live (TenFingersTest). On the song's « Pads live » full screen, ten
 * fingers land at once on ten one-shot pads: each fires on its own finger's down, none waits for another to lift.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class TenFingersStageTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun tenFingersAtOnceFireTenPads() {
        var pads = LivePads(16)
        for (i in 0 until 10) pads = pads.with(i, LiveClip("s$i.wav", "Coup $i", 4, oneShot = true))
        val taps = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                LivePadsFullScreen(
                    LivePadsUi(pads, List(16) { 0 }, editing = null), LivePadsActions(tap = { taps += it }), close = {},
                    tempoBpm = 120.0, beatsPerBar = 4, playing = true, clockOf = { 0 }, effects = {},
                )
            }
        }
        compose.waitForIdle()
        val centres = (0 until 10).map { i ->
            compose.onNodeWithTag("live_full_pad_$i").fetchSemanticsNode().boundsInRoot.center
        }
        compose.onRoot().performTouchInput {
            centres.forEachIndexed { id, c -> down(id, Offset(c.x, c.y)) }
        }
        compose.waitForIdle()
        assertEquals("ten fingers down, ten pads fired", (0 until 10).toList(), taps.sorted())
        compose.onRoot().performTouchInput { for (id in 0 until 10) up(id) }
        compose.waitForIdle()
        assertEquals("lifting fires nothing more", 10, taps.size)
    }
}
