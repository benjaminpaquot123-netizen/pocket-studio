package com.pocketstudio.app.padlive

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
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
import org.robolectric.annotation.GraphicsMode

/** C18T-AILLEURS, point 15a: the challenge asked for with text twice as big, on a page without a « coup » pad. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class C18tAilleursChallengeRoomTest {
    @get:Rule val compose = createComposeRule()

    private fun shown(scale: Float, shots: Boolean): Float {
        val loops = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4))
        val pads = if (shots) loops.withAt(8, LiveClip("h.wav", "Klaxon", 1, oneShot = true)) else loops
        val made = PadChallenge.make(1, PadChallenge.shotsOf(pads, 0), 100.0)
        val ui = PadLiveUi(
            pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 100.0, beatsPerBar = 4, riserBars = 4,
            challenge = made?.let { ChallengeUi.Ready(it) } ?: ChallengeUi.NoShots,
        )
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        compose.waitForIdle()
        val seen = compose.onNodeWithTag("padlive_challenge").fetchSemanticsNode().boundsInRoot
        val h = seen.height / 3f
        println("AIL15a scale $scale shots $shots: seen $h dp, whole ${compose.onNodeWithTag("padlive_challenge").getUnclippedBoundsInRoot()}")
        return h
    }

    /** At least its title and its close button (48 dp) can be seen. */
    @Test fun theChallengeWithoutShotsIsSeenInBigText() = assertTrue("the challenge's frame can't be seen", shown(2f, false) >= 48f)

    /** The same phone without its two system bars. */
    @Test
    @Config(qualifiers = "w360dp-h712dp-port-xxhdpi")
    fun theChallengeWithoutShotsIsSeenInBigTextBetweenTheBars() = assertTrue("the challenge's frame can't be seen", shown(2f, false) >= 48f)

    @Test fun theChallengeWithShotsIsSeenInBigText() = assertTrue("the challenge's frame can't be seen", shown(2f, true) >= 48f)

    @Test fun controlTheChallengeWithoutShotsIsSeen() = assertTrue(shown(1f, false) >= 48f)
}
