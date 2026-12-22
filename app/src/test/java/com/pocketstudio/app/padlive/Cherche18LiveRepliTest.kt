package com.pocketstudio.app.padlive

import androidx.compose.ui.test.down
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.up
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone live: red proofs on « Montée » once « Moins » and « Plus » are touched, and on the tempo's − and + held. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Cherche18LiveRepliTest {
    @get:Rule
    val compose = createComposeRule()

    private fun padLive(actions: PadLiveActions) = compose.setContent {
        PocketStudioTheme {
            PadLiveScreen(
                PadLiveUi(PadLive.newProject().live, List(LivePads.ALL) { 0 }, page = 0, pack = "", playing = true, tempoBpm = 120.0, beatsPerBar = 4, riserBars = 4),
                actions, clockOf = { -1 }, record = {}, still = true,
            )
        }
    }

    private fun run(ms: Int) = repeat(ms / 100) { compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }

    /** Four bars at 120 (8 s): folded and unfolded after one second, the button still says it rises. */
    @Test
    fun theRiserStaysLitOnceFoldedAndUnfolded() {
        padLive(PadLiveActions(riser = {}))
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("padlive_fx_riser").performTouchInput { down(center); up() }
        run(1000)
        compose.onNodeWithTag("padlive_fx_riser_progress").assertExists()
        repeat(2) { compose.onNodeWithTag("padlive_more").performTouchInput { down(center); up() }; run(500) }
        compose.onNodeWithTag("padlive_fx_riser").assertExists()
        compose.onNodeWithTag("padlive_fx_riser_progress").assertExists()
    }

    private fun held(tag: String) {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(tag).performTouchInput { down(center) }
        run(2000)
        compose.onNodeWithTag(tag).performTouchInput { up() }
        run(200)
    }

    /** Witness: Live's « + » held goes on. */
    @Test
    fun theTempoHeldInLiveGoesOn() {
        var steps = 0
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(Project()), LiveActions(nudgeTempo = { steps++ })) } }
        held("live_tempo_plus")
        assertTrue("$steps steps in two seconds", steps > 3)
    }

    /** Pad Live's « + » held goes on too. */
    @Test
    fun theTempoHeldInPadLiveGoesOn() {
        var steps = 0
        padLive(PadLiveActions(nudgeTempo = { steps++ }))
        held("padlive_tempo_more")
        assertTrue("$steps step(s) in two seconds", steps > 3)
    }
}
