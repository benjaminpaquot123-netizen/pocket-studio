package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** LP-55: the Live take kept: « Écouter » and « Partager » are drawn as buttons, whole in every language. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepPadlivePerfButtonsTest {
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

    private fun line(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) {
                PocketStudioTheme { PadLiveScreen(ui(takeDone = true), PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        compose.waitForIdle()
    }

    private var lang by mutableStateOf(Lang.FR)

    /** A button has its own face: its inside, away from its words, is not the line's own colour. */
    @Test
    fun listenAndShareAreDrawnAsButtons() {
        line(1f)
        val image = compose.onNodeWithTag("padlive_perf").captureToImage().toPixelMap()
        val row = node("padlive_perf").boundsInRoot
        val behind = image[image.width / 2, 2]
        val flat = listOf("padlive_perf_listen", "padlive_perf_share").filter { tag ->
            val b = node(tag).boundsInRoot
            assertTrue("$tag: ${b.height / density} dp", b.height / density >= 47.5f)
            val x = (b.left - row.left + 6 * density).toInt()
            image[x, (b.center.y - row.top).toInt()] == behind
        }
        assertTrue("words alone, no button drawn: $flat", flat.isEmpty())
    }

    @Test
    fun theirWordsAreWholeInEveryLanguage() {
        line(1.3f)
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            for (tag in listOf("padlive_perf_listen", "padlive_perf_share")) if (texts(node(tag)).any { cut(it) }) problems += "${l.code} $tag"
            if (texts(node("padlive_perf_text")).any { cut(it) }) problems += "${l.code} text"
        }
        assertTrue("cut: $problems", problems.isEmpty())
    }
}
