package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.app.mixer.OutputWords
import com.pocketstudio.app.mixer.SimpleMixActions
import com.pocketstudio.app.mixer.SimpleMixScreen
import com.pocketstudio.app.mixer.SimpleMixUi
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.model.guide.MixTip
import com.pocketstudio.model.guide.MixTips
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot REP-T17-MIX, the Mode simple's Mix on a phone of 360 x 800. T17-35: a track's ▶ is on the screen, or « ↓ » says the
 * page goes on. T17-27: a track's ▶ moves no fader. T17-71: one hand reaches every track's cap.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class RepT17MixSimpleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun idle(ms: Long = 600) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        idle()
    }

    private fun start(scale: Float = 1f) {
        h.start(simple = true, scale = scale) { session.edit { acidTechnoSong() } }
        tap("tab_simple_Mix")
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot().top.value

    /** The page's own bottom: what lies lower waits under the fold. */
    private fun pageBottom() = compose.onNodeWithTag("simple_mix").getUnclippedBoundsInRoot().bottom.value

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun assertPlayInSightOrSaid() {
        val play = compose.onNodeWithTag("mix_alone_acid").getUnclippedBoundsInRoot()
        val inSight = play.bottom.value <= pageBottom() + 0.5f
        println("T17-35 ▶ ${play.top}..${play.bottom}, page ${pageBottom()}, chip ${shown("scroll_hint")}")
        assertTrue("▶ at ${play.bottom} is under the fold (${pageBottom()}) and nothing says the page goes on", inSight || shown("scroll_hint"))
        if (!inSight) {
            compose.onNodeWithTag("scroll_hint").assertIsDisplayed()
            repeat(3) { if (shown("scroll_hint")) tap("scroll_hint") }
            val after = compose.onNodeWithTag("mix_alone_acid").getUnclippedBoundsInRoot()
            assertTrue("a touch on « ↓ » brings ▶ up: ${after.bottom} under ${pageBottom()}", after.bottom.value <= pageBottom() + 0.5f)
        }
    }

    @Test
    fun thePlayOfEachTrackIsInSightOrSaid() {
        start()
        assertPlayInSightOrSaid()
    }

    @Test
    fun thePlayOfEachTrackIsInSightOrSaidInBigText() {
        start(scale = 1.3f)
        assertPlayInSightOrSaid()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun thePlayOfEachTrackIsInSightOrSaidOnAShortPhone() {
        start()
        assertPlayInSightOrSaid()
    }

    private fun assertTheFadersStay(what: String, act: () -> Unit) {
        val before = top("mix_fader_1")
        act()
        idle()
        println("T17-27 $what: $before -> ${top("mix_fader_1")}")
        assertEquals("$what: the faders stay where they are", before, top("mix_fader_1"), 0.5f)
    }

    @Test
    fun aTracksPlayMovesNoFader() {
        start()
        compose.onNodeWithTag("mix_alone_acid").performScrollTo()
        assertTheFadersStay("▶") { tap("mix_alone_acid") }
        assertTheFadersStay("■") { tap("mix_alone_acid") }
    }

    /** « Partie en boucle » playing, then a track alone: the header's button changes its words, not its place. */
    @Test
    fun aTracksPlayMovesNoFaderWhileThePartLoops() {
        start()
        assertTheFadersStay("the loop starts") { tap("mix_loop") }
        compose.onNodeWithTag("mix_alone_acid").performScrollTo()
        assertTheFadersStay("▶ while it loops") { tap("mix_alone_acid") }
        assertTheFadersStay("■ while it loops") { tap("mix_alone_acid") }
    }

    /** « Ça sature » comes with a track's ▶ and goes: the tip under the faders grows and shrinks, the page at its end. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun theTipComingAndGoingMovesNoFader() {
        val song = acidTechnoSong()
        var tip by mutableStateOf<MixTip?>(MixTips.of(song, clipping = true).first())
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.height(400.dp)) {
                    SimpleMixScreen(
                        SimpleMixUi("Acid techno", simpleTracks(song, mix = true), emptyMap(), 0f, false, null, tip),
                        { FloatArray(64) }, { FloatArray(8) }, SimpleMixActions(), words = { OutputWords.GOOD },
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("simple_mix").performTouchInput { swipeUp() }
        compose.waitForIdle()
        assertTheFadersStay("the tip goes") { tip = null }
        assertTheFadersStay("the tip comes back") { tip = MixTips.of(song, clipping = true).first() }
    }

    /** The point of a fader's cap nearest to the hand, 20 dp around the cap (the whole of what takes it). */
    private fun capInReach(tag: String, hand: SeatOptions.Hand): Boolean {
        val node = compose.onNodeWithTag(tag)
        val f = node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current
        val b = node.getUnclippedBoundsInRoot()
        val screen = compose.onRoot().getUnclippedBoundsInRoot()
        val cap = b.top + 6.dp + (b.bottom - b.top - 12.dp) * (1f - f)
        val x = if (hand == SeatOptions.Hand.LEFT) b.left else b.right
        println("T17-71 $tag cap $cap of ${screen.bottom}, page ${pageBottom()} tip ${compose.onNodeWithTag("mix_tip").getUnclippedBoundsInRoot()}")
        return SeatOptions.reachable(hand, x.value.coerceIn(0f, screen.right.value - 1f), (cap + 18.dp).value, screen.right.value.toInt(), screen.bottom.value.toInt(), 1f)
    }

    @Test
    fun oneHandReachesEveryTracksCap() {
        start()
        val faders = SemanticsMatcher("a track's fader") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("mix_fader_\\d+")) == true }
        val strips = compose.onAllNodes(faders).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        assertTrue("every track of the song: $strips", strips.size >= 3)
        for (tag in strips) {
            compose.onNodeWithTag(tag).performScrollTo()
            idle()
            for (hand in listOf(SeatOptions.Hand.LEFT, SeatOptions.Hand.RIGHT)) assertTrue("$tag out of the $hand thumb's reach", capInReach(tag, hand))
        }
    }
}
