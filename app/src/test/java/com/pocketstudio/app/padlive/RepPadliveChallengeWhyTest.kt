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

/** LP-23: the challenge slower (or faster) than the project says why, and the screen shows one rounded tempo. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepPadliveChallengeWhyTest {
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

    private var shown by mutableStateOf(Lang.FR to 150.0)

    private fun show() {
        compose.setContent {
            I18n.lang = shown.first
            androidx.compose.runtime.key(shown) {
                PocketStudioTheme { PadLiveScreen(ui(shown.second, challenge = challenge(shown.second)), PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun aFastProjectTellsWhyTheChallengeIsSlowerInEveryLanguage() {
        RuntimeEnvironment.setFontScale(1.3f)
        show()
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            shown = l to 150.0
            compose.waitForIdle()
            val why = nodes("padlive_challenge_why").singleOrNull()
            if (why == null) problems += "${l.code}: nothing" else {
                if ("120" !in words(why)) problems += "${l.code}: ${words(why)}"
                if (texts(why).any { cut(it) }) problems += "${l.code}: cut"
                val seen = why.boundsInRoot.height / density
                if (why.size.height / density - seen > 0.5f) problems += "${l.code}: $seen dp seen"
                if (l != Lang.FR && words(why).startsWith("Joué")) problems += "${l.code}: French"
            }
        }
        assertTrue("$problems", problems.isEmpty())
    }

    @Test
    fun aSlowProjectSaysItTooAndAnOrdinaryOneSaysNothing() {
        shown = Lang.FR to 70.0
        show()
        assertTrue("80 said", nodes("padlive_challenge_why").any { "80" in words(it) })
        shown = Lang.FR to 100.0
        compose.waitForIdle()
        assertEquals(0, nodes("padlive_challenge_why").size)
    }

    /** 99.6 BPM: the bar and the challenge both say 100, and no reason is given for a tempo that is the same. */
    @Test
    fun bothPlacesRoundTheTempoTheSameWay() {
        shown = Lang.FR to 99.6
        show()
        assertTrue("the challenge: ${words(node("padlive_challenge_bpm"))}", "100" in words(node("padlive_challenge_bpm")))
        assertTrue("the bar: ${words(node("padlive_tempo"))}", "100" in words(node("padlive_tempo")))
        assertEquals(0, nodes("padlive_challenge_why").size)
    }

    /** The line takes no room of its own: « À moi ! » stays where it is without it (BenchAmeneesTest could no longer touch it). */
    @Test
    fun theLineDoesNotPushTheChallengeButtonsDown() {
        show()
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            shown = l to 120.0
            compose.waitForIdle()
            val before = node("padlive_challenge_go").positionInRoot.y
            shown = l to 150.0
            compose.waitForIdle()
            val moved = (node("padlive_challenge_go").positionInRoot.y - before) / density
            if (moved > 2f) problems += "${l.code}: $moved dp lower"
        }
        assertTrue("$problems", problems.isEmpty())
    }
}
