package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F15-B, LP-35: a challenge missed says which hit (its place in the rhythm and its pad) was wrong. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F15bMissedHitTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads: LivePads = PadLive.newProject().live.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)).withAt(9, LiveClip("l.wav", "Laser", 1, oneShot = true))

    private fun missedLine(result: (PadChallenge.Challenge) -> PadChallenge.Result): Pair<PadChallenge.Challenge, String?> {
        val c = PadChallenge.make(2, PadChallenge.shotsOf(pads, 0), 100.0)!!
        compose.setContent { PocketStudioTheme { ChallengePanel(ChallengeUi.Done(c, result(c)), pads, ChallengeActions()) } }
        compose.waitForIdle()
        val text = compose.onAllNodesWithTag("padlive_challenge_missed", useUnmergedTree = true).fetchSemanticsNodes()
            .firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString()
        return c to text
    }

    @Test
    fun aMissedHitIsNamedByItsPlaceAndItsPad() {
        val (c, line) = missedLine { c -> PadChallenge.Result(3, c.hits.size, 0, 1, listOf(true, false, true, true), 0) }
        val pad = padName(c.hits[1].pad)
        assertTrue("« $line » names the 2nd hit on $pad", line != null && line.contains("2") && line.contains(pad))
    }

    @Test
    fun aPerfectTryNamesNothing() {
        val (_, line) = missedLine { c -> PadChallenge.Result(c.hits.size, c.hits.size, 0, 3, List(c.hits.size) { true }, 0) }
        assertTrue("nothing to go over: « $line »", line == null)
    }
}
