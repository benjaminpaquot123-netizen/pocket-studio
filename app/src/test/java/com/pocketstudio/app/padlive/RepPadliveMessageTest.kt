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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** LP-06: « Ta prise est sur le pad B1 » is read whole, its first letter clear of the edge. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepPadliveMessageTest {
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

    private var lang by mutableStateOf(Lang.FR)

    @Test
    fun theWordAfterATakeIsWholeInEveryLanguage() {
        RuntimeEnvironment.setFontScale(1.3f)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) {
                PocketStudioTheme {
                    PadLiveScreen(
                        ui(message = com.pocketstudio.model.i18n.tr("Ta prise est sur le pad %1\$s%2\$d.", "B", 1)), PadLiveActions(), clockOf = { -1 }, still = true,
                    )
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            val n = node("padlive_message")
            val b = n.boundsInRoot
            if (b.left / density < 12f) problems += "${l.code}: ${b.left / density} dp from the edge"
            if (n.size.height - b.height > 1f || n.size.width - b.width > 1f) problems += "${l.code}: hidden in part"
            if (cut(n)) problems += "${l.code}: cut"
        }
        assertTrue("$problems", problems.isEmpty())
    }

    /** A performance just kept, then a take placed: the message was written over the last row of pads. */
    @Test
    fun theWordAfterATakeIsNeverWrittenOverThePads() {
        RuntimeEnvironment.setFontScale(1.3f)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) {
                PocketStudioTheme {
                    PadLiveScreen(
                        ui(message = com.pocketstudio.model.i18n.tr("Ta prise est sur le pad %1\$s%2\$d.", "B", 1), takeDone = true),
                        PadLiveActions(), clockOf = { -1 }, still = true,
                    )
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            val under = (0 until PadLive.PAGE_SIZE).maxOf { node("padlive_pad_$it").boundsInRoot.bottom }
            val top = node("padlive_message").boundsInRoot.top
            if (top < under) problems += "${l.code}: ${(under - top) / density} dp over the pads"
            // LP-54: the kept performance's band stays, its ✕ with it, and the word is whole in it.
            for (tag in listOf("padlive_perf", "padlive_perf_close")) if (nodes(tag).isEmpty()) problems += "${l.code}: no $tag"
            nodes("padlive_perf").singleOrNull()?.let { if (it.boundsInRoot.top < under) problems += "${l.code}: the band over the pads" }
            if (cut(node("padlive_message"))) problems += "${l.code}: cut"
        }
        assertTrue("$problems", problems.isEmpty())
    }

    /** Every word Pad Live says, the long ones too, is whole in the kept performance's band (360 dp, 130 %). */
    @Test
    fun everyWordIsWholeInTheKeptBand() {
        RuntimeEnvironment.setFontScale(1.3f)
        var word by mutableStateOf(0)
        val words = listOf<() -> String>(
            { com.pocketstudio.model.i18n.tr("▶ joue la musique du projet et les pads allumés. Touche un pad pour le lancer.") },
            { com.pocketstudio.model.i18n.tr("La prise part avec la musique : appuie sur ▶ Jouer ou lance une boucle.") },
            { com.pocketstudio.model.i18n.tr("Pas assez de mémoire pour enregistrer : ferme d'autres applis et réessaie.") },
            { com.pocketstudio.model.i18n.tr("Aucun pad vide : vide un pad, ou mets la prise dans une brique.") },
            { com.pocketstudio.model.i18n.tr("Ta prise est dans une brique du Live (Plus › Briques).") },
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
