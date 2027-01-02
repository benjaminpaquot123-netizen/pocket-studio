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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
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

/** LP-PETITS: no text of the challenges and of the pages under 10 sp, and « Enregistrer ce que je joue » read whole (360 dp, 130 %). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepRestesBSmallTextTest {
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
        canUndo = canUndo, message = message, challenge = challenge, takeDone = takeDone, perfSeconds = 42, played = played,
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

    private var measurer: TextMeasurer? = null

    /**
     * The size drawn, in sp. A text that got smaller keeps its style's size in layoutInput: the size is the one, by half
     * points as the app searches it, whose line is as wide as the line drawn.
     */
    private fun size(n: SemanticsNode): Float {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        val line = (0 until r.lineCount).maxBy { r.getLineRight(it) - r.getLineLeft(it) }
        val said = r.layoutInput.text.text.substring(r.getLineStart(line), r.getLineEnd(line, visibleEnd = true))
        if (said.isBlank()) return r.layoutInput.style.fontSize.value
        val drawn = r.getLineRight(line) - r.getLineLeft(line)
        val style = r.layoutInput.style.copy(lineHeight = TextUnit.Unspecified)
        return generateSequence(style.fontSize.value) { it - 0.5f }.takeWhile { it >= 1f }
            .minBy { kotlin.math.abs(measurer!!.measure(said, style.copy(fontSize = it.sp), softWrap = false).multiParagraph.maxIntrinsicWidth - drawn) }
    }

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (n.config.getOrNull(SemanticsProperties.Text) != null) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }

    private fun words(n: SemanticsNode): String = texts(n).joinToString(" ") { t -> t.config[SemanticsProperties.Text].joinToString("") { it.text } }

    private fun tag(n: SemanticsNode): String? =
        generateSequence(n) { it.parent }.mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.firstOrNull()

    /** Every text on screen, but the pads' own, the effects pad's and « Tout couper » (not the challenges nor the pages). */
    internal fun small(): List<String> = compose.onAllNodes(
        SemanticsMatcher("texts") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true,
    ).fetchSemanticsNodes().filter { n -> tag(n).orEmpty().let { t -> OTHERS.none { t.startsWith(it) } } }
        .filter { size(it) < 9.99f }.map { "${tag(it)} « ${words(it)} » ${size(it)} sp" }

    private var shown by mutableStateOf<Triple<Lang, String, Int>>(Triple(Lang.FR, PadLive.PACKS.first().id, 0))

    private fun show() = compose.setContent {
        measurer = TextMeasurer(LocalFontFamilyResolver.current, LocalDensity.current, LayoutDirection.Ltr)
        I18n.lang = shown.first
        androidx.compose.runtime.key(shown, played) {
            val ui = when (shown.third) {
                0 -> ui(pack = shown.second)
                1 -> ui(bpm = 150.0, challenge = challenge(150.0))
                else -> ui(bpm = 70.0, challenge = challenge(70.0))
            }
            PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }, still = true) }
        }
    }

    private val OTHERS = listOf("padlive_pad_", "padlive_name_", "padlive_word_", "padlive_fx_", "padlive_stop_all")

    private fun noSmallText(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        show()
        val problems = LinkedHashSet<String>()
        for (l in Lang.entries) {
            for (pack in PadLive.PACKS) {
                shown = Triple(l, pack.id, 0)
                compose.waitForIdle()
                problems += small().map { "${l.code} $it" }
                problems += texts(node("padlive_pack")).filter { cut(it) }.map { "${l.code} pack cut: ${words(it)}" }
            }
            for (case in 1..2) {
                shown = Triple(l, PadLive.PACKS.first().id, case)
                compose.waitForIdle()
                problems += small().map { "${l.code} $it" }
                problems += texts(node("padlive_challenge_why")).filter { cut(it) }.map { "${l.code} why cut: ${words(it)}" }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun noTextOfTheChallengesAndPagesIsUnderTenSp() = noSmallText(1f)

    @Test
    fun noTextOfTheChallengesAndPagesIsUnderTenSpInLargeText() = noSmallText(1.3f)

    private var played by mutableStateOf<PlayedTakeUi>(PlayedTakeUi.Ready)

    private fun recordIsWhole(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        show()
        val problems = ArrayList<String>()
        for (more in listOf(false, true)) for (l in Lang.entries) for (state in listOf(PlayedTakeUi.Ready, PlayedTakeUi.Armed, PlayedTakeUi.Recording(12), PlayedTakeUi.Ending)) {
            shown = Triple(l, PadLive.PACKS.first().id, 0)
            played = state
            compose.waitForIdle()
            if (more) compose.onNodeWithTag("padlive_more").performClick()
            compose.waitForIdle()
            val said = node("padlive_played_words")
            if (cut(said) || size(said) < 9.99f) problems += "${l.code} more=$more « ${words(said)} » ${size(said)} sp, ${said.size.width / density} dp"
            // Its neighbours in the row keep their words whole too.
            for (n in texts(node("padlive_more"))) if (cut(n)) problems += "${l.code} more=$more cut: ${words(n)}"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun recordWhatIPlayIsReadWholeInEveryLanguage() = recordIsWhole(1.3f)

    @Test
    fun recordWhatIPlayIsReadWholeAtTheOrdinarySize() = recordIsWhole(1f)
}
