package com.pocketstudio.app.padlive

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C18T-50, V1-094 lying down: with the red row pinned, « Plus » shows what it opens (its effects, or its buttons
 * under a challenge), and « Tout couper » stays whole.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land-hdpi")
class C18t50MoreLyingTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.mapIndexed { i, p ->
        LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain)
    })

    private fun openMore(challenge: ChallengeUi = ChallengeUi.Off) {
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 124.0, beatsPerBar = 4, riserBars = 4, challenge = challenge),
                    PadLiveActions(), clockOf = { 0 }, still = true,
                )
            }
        }
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
    }

    /** What shows of [tag], cut by the scrolling column, against its whole height. */
    private fun whole(tag: String) {
        val n = compose.onNodeWithTag(tag).fetchSemanticsNode()
        assertTrue("$tag is whole: ${n.boundsInRoot.height} of ${n.size.height}", n.boundsInRoot.height >= n.size.height - 1f)
    }

    @Test
    fun moreShowsItsEffects() {
        openMore()
        for (t in listOf("padlive_fx_riser", "padlive_fx_brake", "padlive_fx_stutter", "padlive_stop_all")) whole(t)
    }

    @Test
    fun moreShowsItsButtonsUnderAChallenge() {
        openMore(ChallengeUi.NoShots)
        for (t in listOf("padlive_party_open", "padlive_stop_all")) whole(t)
    }
}
