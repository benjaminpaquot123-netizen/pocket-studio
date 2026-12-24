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

/** Lot C18T-26: the words this lot wrote are whole in their band, in every language (360 dp, 130 %). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class C18t26MotsTest {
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

    private var lang by mutableStateOf(Lang.FR)

    /** V1-007 (▶) and C18-live-50 (a pack that failed, the longest name). */
    @Test
    fun theWordsOfThisLotAreWholeInTheBand() {
        RuntimeEnvironment.setFontScale(1.3f)
        var word by mutableStateOf(0)
        val words = listOf<() -> String>(
            { com.pocketstudio.model.i18n.tr("▶ joue la musique du projet et la première ligne de la page qui a une boucle.") },
            { com.pocketstudio.model.i18n.tr("Le pack %s ne s'est pas chargé. Choisis-le encore pour réessayer.", PadLive.PACKS.map { packName(it) }.maxBy { it.length }) },
        )
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang, word) {
                PocketStudioTheme { PadLiveScreen(ui(message = words[word](), takeDone = true), PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) for (w in words.indices) {
            lang = l
            word = w
            compose.waitForIdle()
            val n = node("padlive_message")
            val under = (0 until PadLive.PAGE_SIZE).maxOf { node("padlive_pad_$it").boundsInRoot.bottom }
            if (cut(n)) problems += "${l.code} $w: cut"
            if (n.size.height - n.boundsInRoot.height > 1f) problems += "${l.code} $w: hidden in part"
            if (node("padlive_perf").boundsInRoot.top < under) problems += "${l.code} $w: over the pads"
        }
        assertTrue("$problems", problems.isEmpty())
    }
}
