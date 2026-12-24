package com.pocketstudio.app.padlive

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C18T-50, C18-live-126: « Lecture arrêtée et aucun autre pad allumé, chaque doigt posé sur un pad « Coup » donne un
 * coup. » Two fingers rolling on one pad: the second lands before the first is up, on the page and in « Gros pads ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t50TwoFingersTest {
    @get:Rule
    val compose = createComposeRule()

    private fun pads(oneShot: Boolean): LivePads = PadLive.placed(LivePads(), 0, listOf(LiveClip("k.wav", "Kick", 1, oneShot = oneShot)))
    private fun ui(oneShot: Boolean, playing: Boolean = false) = PadLiveUi(
        pads(oneShot), List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = playing, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = true, takeDone = false, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null,
    )

    /** How many hits are heard from three touches of one pad: one finger, or two that overlap a little as a drummer's do. */
    private fun hits(overlap: Boolean, party: Boolean = false, oneShot: Boolean = true, playing: Boolean = false): Int {
        var n = 0
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui(oneShot, playing), PadLiveActions(touch = { _, down -> if (down) n++ }), clockOf = { -1 }, still = true, partyAtStart = party) } }
        val box = compose.onNodeWithTag(if (party) "padlive_party_pad_0" else "padlive_pad_0", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val a = box.center + Offset(-12f, 12f)
        val b = box.center + Offset(12f, 12f)
        compose.onRoot().performTouchInput {
            down(0, a)
            if (!overlap) up(0)
            advanceEventTime(40)
            down(1, b)
            if (overlap) up(0)
            advanceEventTime(40)
            if (!overlap) up(1)
            down(0, a)
            if (overlap) up(1)
            advanceEventTime(40)
            up(0)
        }
        compose.waitForIdle()
        return n
    }

    /** Witness: three separate touches, three hits. */
    @Test
    fun threeSeparateTouchesAreThreeHits() = assertEquals(3, hits(overlap = false))

    @Test
    fun twoFingersRollingLoseNoHit() = assertEquals("hits heard from three touches", 3, hits(overlap = true))

    @Test
    fun threeSeparateTouchesAreThreeHitsInBigPads() = assertEquals(3, hits(overlap = false, party = true))

    @Test
    fun twoFingersRollingLoseNoHitInBigPads() = assertEquals("hits heard from three touches", 3, hits(overlap = true, party = true))

    /** A loop is not a drum: a second finger on it must not stop what the first one just started. */
    @Test
    fun aLoopStillAnswersOneFingerAtATime() = assertEquals(1, hits(overlap = true, oneShot = false))

    /**
     * Fresh review: while the music plays, a hit waits for its beat and a second touch takes it back (the engine's
     * ClipLauncher.toggle): a finger rolling over the first one must not silence it.
     */
    @Test
    fun whileTheMusicPlaysASecondFingerTakesNoHitBack() = assertEquals(1, hits(overlap = true, playing = true))

    @Test
    fun whileTheMusicPlaysASecondFingerTakesNoHitBackInBigPads() = assertEquals(1, hits(overlap = true, party = true, playing = true))
}
