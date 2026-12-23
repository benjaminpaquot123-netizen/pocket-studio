package com.pocketstudio.app.padlive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-31: what Pad Live says, read whole in every language, standing up and lying down: the word of each pad, the red
 * button and how to end its take, the line of both takes, and the names of low pads in a large text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w920dp-h1040dp-xxhdpi")
class C18t31PadLiveCoucheTest {
    @get:Rule
    val compose = createComposeRule()

    /** What is left to the app on a phone, in dp, at a language and a text size. */
    private data class Phone(val size: String, val text: Float, val lang: Lang) {
        val width = size.substringBefore('x').toInt()
        val height = size.substringAfter('x').toInt()
        override fun toString() = "$size $text ${lang.code}"
    }

    private val starter: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )
    private fun ui(pads: LivePads = starter, played: PlayedTakeUi = PlayedTakeUi.Ready) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4, canUndo = false, played = played,
    )

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun phones(sizes: List<String>, texts: List<Float>, langs: List<Lang> = Lang.entries) =
        sizes.flatMap { s -> texts.flatMap { t -> langs.map { Phone(s, t, it) } } }

    /** Pad Live on each of [phones], one after the other: [look] at its tagged texts. */
    private fun onEach(phones: List<Phone>, pads: LivePads = starter, look: (Phone, Map<String, SemanticsNode>) -> Unit) {
        var now by mutableStateOf(phones.first())
        compose.setContent {
            I18n.lang = now.lang
            key(now) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, now.text)) {
                    PocketStudioTheme {
                        Box(Modifier.requiredSize(now.width.dp, now.height.dp)) { PadLiveScreen(ui(pads = pads), PadLiveActions(), clockOf = { -1 }, still = true) }
                    }
                }
            }
        }
        for (p in phones) {
            now = p
            compose.waitForIdle()
            val texts = compose.onAllNodes(
                SemanticsMatcher("a tagged text") { SemanticsProperties.Text in it.config && SemanticsProperties.TestTag in it.config }, useUnmergedTree = true,
            ).fetchSemanticsNodes()
            look(p, texts.associateBy { it.config[SemanticsProperties.TestTag] })
        }
    }

    /** The text of [n] loses its end or breaks inside a word. */
    private fun cut(n: SemanticsNode): Boolean {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        if (r.lineCount > 1) return !WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(0)
    }

    private fun words(n: SemanticsNode) = n.config[SemanticsProperties.Text].joinToString("") { it.text }

    private fun none(what: String, problems: List<String>) = assertTrue("$what (${problems.size}): ${problems.take(20)}", problems.isEmpty())

    /** [n] ends in the middle of a word, or shows a slice of a line. */
    private fun sliced(n: SemanticsNode): Boolean {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        val text = r.layoutInput.text.text
        val last = r.lineCount - 1
        val broken = (0 until last).any { l -> r.getLineEnd(l).let { e -> e < text.length && text[e - 1] !in " -\u00AD" && text[e] != ' ' && text[e].code < 0x2E80 } }
        return broken || r.getLineBottom(last) > r.size.height + 1f || (r.didOverflowHeight && !r.isLineEllipsized(last))
    }

    /** C18-langues-03, C18-live-106: « boucle », « coup », « tenir », « coup · 1 ». */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun theWordOfEachPadIsWholeInEveryLanguage() {
        val problems = ArrayList<String>()
        // The three modes, alone and in a group.
        val pads = PadLive.placed(LivePads(), 0, List(16) { i ->
            LiveClip("x.wav", "Kick", 4, oneShot = i % 3 == 0, hold = i % 3 == 1, group = if (i < 8) 0 else 4)
        })
        onEach(phones(listOf("360x640", "360x688", "360x780", "780x336"), listOf(1f)), pads = pads) { p, texts ->
            val said = texts.filterKeys { it.startsWith("padlive_word_") }
            assertEquals("$p: a word on each pad", 16, said.size)
            for ((tag, n) in said) if (cut(n)) problems += "$p $tag « ${words(n)} »"
        }
        none("a pad's word cut", problems)
    }

    /** C18-langues-04: the red button, then how to end its take. */
    @Test
    fun theRecordButtonAndItsEndAreWholeInEveryLanguage() {
        val problems = ArrayList<String>()
        val places = listOf("360x640", "360x688", "360x780", "820x336", "802x336", "780x336", "761x336", "740x336", "720x336", "640x336", "640x312").flatMap { size -> Lang.entries.map { size to it } }
        var now by mutableStateOf<Pair<Pair<String, Lang>, PlayedTakeUi>>(places.first() to PlayedTakeUi.Ready)
        compose.setContent {
            val (place, played) = now
            I18n.lang = place.second
            key(place) {
                PocketStudioTheme {
                    Box(Modifier.requiredSize(place.first.substringBefore('x').toInt().dp, place.first.substringAfter('x').toInt().dp)) {
                        PadLiveScreen(ui(played = played), PadLiveActions(), clockOf = { -1 }, still = true)
                    }
                }
            }
        }
        for (open in listOf(false, true)) for (place in places) for (played in listOf(PlayedTakeUi.Ready, PlayedTakeUi.Armed, PlayedTakeUi.Recording(12), PlayedTakeUi.Ending)) {
            now = place to played
            compose.waitForIdle()
            if (open && compose.onAllNodesWithTag("padlive_more_dots", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithTag("padlive_more").performClick()
                compose.waitForIdle()
            }
            val said = compose.onNodeWithTag("padlive_played_words", useUnmergedTree = true).fetchSemanticsNode()
            if (cut(said)) problems += "$place « ${words(said)} »${if (open) " with « Plus » open" else ""}"
        }
        none("the red button cut", problems)
    }

    /** The red button's « ? » gives its room on a small phone lying down: its words are still said, by the bar's « ? ». */
    @Test
    fun theRedButtonKeepsItsHelpInTheBar() {
        var width by mutableStateOf(640)
        compose.setContent {
            key(width) { PocketStudioTheme { Box(Modifier.requiredSize(width.dp, 336.dp)) { PadLiveScreen(ui(), PadLiveActions(), clockOf = { -1 }, still = true) } } }
        }
        val own = "help_" + com.pocketstudio.app.help.ScreenHelp.PADLIVE_PLAYED.term
        val about = androidx.compose.ui.test.SemanticsMatcher("helps with the red button") { com.pocketstudio.ui.HelpAbout in it.config && "padlive_played" in it.config[com.pocketstudio.ui.HelpAbout] }
        for (w in listOf(640, 761, 820)) {
            width = w
            compose.waitForIdle()
            compose.onAllNodesWithTag(own).assertCountEquals(if (w < 820) 0 else 1)
            compose.onAllNodes(about).assertCountEquals(1)
        }
        width = 640
        compose.waitForIdle()
        compose.onNode(about).performClick()
        compose.onNodeWithText(com.pocketstudio.app.help.ScreenHelp.PADLIVE_PLAYED.text, substring = true).assertExists()
    }

    /** PADLIVE-COUCHE, left over: standing up, the line of both takes went away without a word. */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun theLineOfBothTakesStaysStandingUp() {
        val problems = ArrayList<String>()
        val sizes = listOf("360x592", "360x640", "360x688", "360x727", "360x780", "411x731", "411x800", "411x853", "411x891")
        onEach(phones(sizes, listOf(1f, 1.15f, 1.3f, 1.5f, 2f))) { p, texts ->
            val line = texts["padlive_two_takes"]
            if (line == null) problems += "$p absent" else if (cut(line)) problems += "$p cut"
        }
        none("the line of both takes", problems)
    }

    /** PADLIVE-COUCHE, left over: « Acid-303-Lo / op » on a low pad. Whole, or a clean « … ». */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun noNameIsSlicedOnALowPad() {
        val problems = ArrayList<String>()
        onEach(phones(listOf("411x610", "411x648", "411x706", "411x720", "640x336", "752x336"), listOf(1.3f, 1.5f, 2f), listOf(Lang.FR, Lang.DE, Lang.AR, Lang.JA))) { p, texts ->
            val names = texts.filterKeys { it.startsWith("padlive_name_") }
            assertEquals("$p: a name on each pad", PadLive.filled(starter, 0), names.size)
            for ((tag, n) in names) if (sliced(n)) problems += "$p $tag « ${words(n)} »"
        }
        none("a name sliced", problems)
    }

    /** The same for a long name of one word, as an imported sound has. */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun noLongWordIsSlicedOnALowPad() {
        val problems = ArrayList<String>()
        val long = PadLive.placed(LivePads(), 0, List(8) { LiveClip("x.wav", listOf("kick_acid303loop", "Percussionloop", "Caisse claire")[it % 3], 4) })
        onEach(phones(listOf("411x610", "411x706", "640x336"), listOf(1.3f, 1.5f, 2f), listOf(Lang.FR)), long) { p, texts ->
            for ((tag, n) in texts.filterKeys { it.startsWith("padlive_name_") }) if (sliced(n)) problems += "$p $tag « ${words(n)} »"
        }
        none("a name sliced", problems)
    }

    /** « Plus » folding: the line comes back once and stays, the pads only grow. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theLineDoesNotFlashWhilePlusFolds() {
        val problems = ArrayList<String>()
        var text by mutableStateOf(1f)
        compose.setContent {
            key(text) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, text)) {
                    PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(), clockOf = { -1 }, still = true) }
                }
            }
        }
        for (t in listOf(1f, 1.3f, 1.5f)) {
            text = t
            compose.waitForIdle()
            compose.onNodeWithTag("padlive_more").performClick()
            compose.waitForIdle()
            compose.mainClock.autoAdvance = false
            compose.onNodeWithTag("padlive_more").performClick()
            val seen = List(60) {
                compose.mainClock.advanceTimeByFrame()
                compose.waitForIdle()
                val line = compose.onAllNodes(hasTestTag("padlive_two_takes"), useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.isPlaced }
                line to compose.onNodeWithTag("padlive_pad_0").fetchSemanticsNode().size.height
            }
            compose.mainClock.autoAdvance = true
            if (!seen.last().first || seen.zipWithNext().any { (a, b) -> a.first && !b.first }) problems += "$t line ${seen.map { it.first }}"
            if (seen.zipWithNext().any { (a, b) -> b.second < a.second }) problems += "$t pads ${seen.map { it.second }}"
        }
        none("while « Plus » folded", problems)
    }
}
