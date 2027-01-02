package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T12-82: the challenge open, « Plus » open and a pack just loaded: the pads keep a size a finger can touch. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepPadlivePadsRoomTest {
    @get:Rule
    val compose = createComposeRule()

    private val density get() = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics.density

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val starter: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )

    private fun ui(
        bpm: Double = 100.0, pads: LivePads = starter, pack: String = "fete", busy: String? = null, canUndo: Boolean = false,
        message: String? = null, challenge: ChallengeUi = ChallengeUi.Off, takeDone: Boolean = false,
    ) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = pack, playing = false, tempoBpm = bpm, beatsPerBar = 4, riserBars = 4, busy = busy,
        canUndo = canUndo, message = message, challenge = challenge, takeDone = takeDone, perfSeconds = 42,
    )

    private fun challenge(bpm: Double) = ChallengeUi.Ready(PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), challengeBpm(bpm)!!)!!)

    private fun nodes(tag: String): List<SemanticsNode> = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes()

    private fun node(tag: String): SemanticsNode = nodes(tag).single()

    /** The text of [n] is cut, ellipsized or breaks inside a word. */
    private fun cut(n: SemanticsNode): Boolean {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        if (r.lineCount > 1) return !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(0)
    }

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (n.config.getOrNull(SemanticsProperties.Text) != null) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }

    private fun words(n: SemanticsNode): String = texts(n).joinToString(" ") { t -> t.config[SemanticsProperties.Text].joinToString("") { it.text } }

    @Test
    fun thePadsStayTouchableWithTheChallengeMoreAndThePackOffer() {
        var shown by mutableStateOf(ui(pads = LivePads()))
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(), clockOf = { -1 }, still = true) } }
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_fete").performClick()
        compose.waitForIdle()
        shown = ui(pads = LivePads(), busy = "fete")
        compose.waitForIdle()
        shown = ui(canUndo = true, challenge = challenge(100.0))
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        assertEquals("the pack's offer shows", 1, nodes("padlive_pack_offer").size)
        val small = (0 until PadLive.PAGE_SIZE).map { it to node("padlive_pad_$it").boundsInRoot }
            .filter { (_, b) -> b.height / density < 47.5f || b.width / density < 47.5f }
            .map { (p, b) -> "pad ${p + 1}: ${(b.width / density).toInt()}x${(b.height / density).toInt()} dp" }
        assertTrue("pads too small to touch: $small", small.isEmpty())
        val close = node("padlive_challenge_close").boundsInRoot
        assertTrue("the challenge can still be closed: ${close.height / density} dp", close.height / density >= 47f)
    }

    /** Karim (HumanPadLivePersonasTest): « Plus » left open, then « Défi »: « À moi ! » under the finger, LP-23's line shown or not. */
    @Test
    @Config(qualifiers = com.pocketstudio.app.human.HumanTester.PHONE)
    fun aChallengeOpenedWithMoreLeftOpenShowsItsButtons() {
        var shown by mutableStateOf(ui())
        compose.setContent { PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(), clockOf = { -1 }, still = true) } }
        val problems = ArrayList<String>()
        for (bpm in listOf(100.0, 125.0)) {
            shown = ui(bpm)
            compose.waitForIdle()
            if (nodes("padlive_more_fold").isEmpty()) compose.onNodeWithTag("padlive_more").performClick()
            compose.waitForIdle()
            assertEquals("« Plus » open", 1, nodes("padlive_more_fold").size)
            shown = ui(bpm, challenge = challenge(bpm))
            compose.waitForIdle()
            assertEquals("LP-23's line at $bpm", if (bpm > 120) 1 else 0, nodes("padlive_challenge_why").size)
            for (tag in listOf("padlive_challenge_listen", "padlive_challenge_go")) {
                val seen = node(tag).boundsInRoot.height / density
                if (seen < 47.5f) problems += "$bpm BPM, $tag: $seen dp seen"
            }
        }
        assertTrue("$problems", problems.isEmpty())
    }
}
