package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F15-B, LP-41: on the player's turn, the pad of the next hit is lit and a mark shows that hit in the rhythm. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F15bYourTurnCueTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.newProject().live.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true))

    private fun said(tag: String): String = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        .firstOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty()

    @Test
    fun theNextPadIsLitAndTheNextHitMarked() {
        val c = PadChallenge.make(2, PadChallenge.shotsOf(pads, 0), 100.0)!!
        val next = c.hits[1].pad
        val other = c.hits[0].pad
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 100.0, beatsPerBar = 4, riserBars = 4, challenge = ChallengeUi.YourTurn(c, 1)),
                    PadLiveActions(), clockOf = { -1 }, still = true,
                )
            }
        }
        compose.waitForIdle()
        val cue = tr("à taper maintenant")
        assertTrue("pad ${padName(next)}: « ${said("padlive_pad_$next")} »", said("padlive_pad_$next").contains(cue))
        assertTrue("pad ${padName(other)} waits: « ${said("padlive_pad_$other")} »", !said("padlive_pad_$other").contains(cue))
        assertEquals(1, compose.onAllNodesWithTag("padlive_challenge_cue", useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
