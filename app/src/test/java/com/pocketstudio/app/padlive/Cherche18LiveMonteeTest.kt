package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.down
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.up
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: the « Montée » button goes out when ■ cuts the Montée. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Cherche18LiveMonteeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theRiserGoesOutWhenThePlaybackStops() {
        var playing by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(PadLive.newProject().live, List(LivePads.ALL) { 0 }, page = 0, pack = "", playing = playing, tempoBpm = 120.0, beatsPerBar = 4, riserBars = 4),
                    PadLiveActions(riser = {}),
                    clockOf = { -1 }, record = {}, still = true,
                )
            }
        }
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("padlive_fx_riser").performTouchInput { down(center); up() }
        repeat(10) { compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
        compose.onNodeWithTag("padlive_fx_riser_progress").assertExists()
        playing = false
        repeat(3) { compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
        compose.onNodeWithTag("padlive_fx_riser_progress").assertDoesNotExist()
    }
}
