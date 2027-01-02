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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-PADLIVE-COUCHE: Pad Live in a large text (130, 150 and 200 %), standing up and lying down, in every language.
 * The capture matrix lets this screen's « … » pass: only this test (and [RepT17PadliveWordsTest]) sees them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w920dp-h1040dp-xxhdpi")
class RepPadliveCoucheTest {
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
    private val ui = PadLiveUi(
        starter, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4, canUndo = false,
    )

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun phones(sizes: List<String>, texts: List<Float> = BIG, langs: List<Lang> = Lang.entries) =
        sizes.flatMap { s -> texts.flatMap { t -> langs.map { Phone(s, t, it) } } }

    /** Pad Live on each of [phones], one after the other: [look] at its tagged texts. */
    private fun onEach(phones: List<Phone>, look: (Phone, Map<String, SemanticsNode>) -> Unit) {
        var now by mutableStateOf(phones.first())
        compose.setContent {
            I18n.lang = now.lang
            key(now) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, now.text)) {
                    PocketStudioTheme {
                        Box(Modifier.requiredSize(now.width.dp, now.height.dp)) { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }, still = true) }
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

    /** PADC-01: lying down, the line of both takes is read to its end (it lost it in German from 130 %, in French at 200 %). */
    @Test
    fun lyingDownTheLineOfBothTakesIsWhole() {
        val problems = ArrayList<String>()
        onEach(phones(listOf("640x336", "692x336", "720x336", "752x336", "780x336"))) { p, texts ->
            val line = texts["padlive_two_takes"]
            if (line == null || cut(line)) problems += "$p"
        }
        none("the line of both takes is cut", problems)
    }

    /** PADC-01: its three lines are a scroll away, whole on the screen. */
    @Test
    fun lyingDownAScrollShowsTheLineOfBothTakes() {
        val problems = ArrayList<String>()
        onEach(phones(listOf("640x336", "752x336"), langs = listOf(Lang.DE, Lang.FR))) { p, _ ->
            val line = compose.onNodeWithTag("padlive_two_takes", useUnmergedTree = true).performScrollTo().fetchSemanticsNode()
            if (line.boundsInRoot.height < line.size.height - 1) problems += "$p: ${line.boundsInRoot} of ${line.size}"
        }
        none("the line of both takes is not whole on the screen", problems)
    }

    /** PADC-02: a pad's word (its mode) and its name never cross, in a tall script (Arabic, Hindi) no more than in another. */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-hdpi")
    fun noNameTouchesTheWordOfItsPad() {
        val problems = ArrayList<String>()
        onEach(phones(listOf("360x624", "360x720", "411x636", "411x852", "752x336"))) { p, texts ->
            for (pad in 0 until PadLive.PAGE_SIZE) {
                val name = texts["padlive_name_$pad"] ?: continue
                val word = texts["padlive_word_$pad"]
                // Only a pad under 40 dp, too low for two texts, may leave its word (it had room for a « … » alone).
                if (word == null) {
                    val high = compose.onNodeWithTag("padlive_pad_$pad", useUnmergedTree = true).fetchSemanticsNode().size.height / 1.5f
                    if (high >= 40f) problems += "$p pad $pad: no word on $high dp"
                    continue
                }
                if (p.width < p.height && p.lang in WHOLE_WORDS[p.text].orEmpty() && cut(word)) problems += "$p pad $pad: « ${words(word)} » is cut"
                // Without room a word does not end in « … », it gets tiny: never under the smallest this screen had before (10.7 dp).
                if (word.size.height / 1.5f < 10.5f) problems += "$p pad $pad: « ${words(word)} » is ${word.size.height / 1.5f} dp high"
                val over = word.positionInRoot.y + word.size.height - name.positionInRoot.y
                if (over > 0.5f) problems += "$p pad $pad: « ${words(name)} » $over px over « ${words(word)} »"
            }
        }
        none("names over the word of their pad", problems)
    }

    /** PADC-03: « Acid-303-Loop », German, whole on a 411 dp phone in a large text. */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun theGermanAcidLoopIsWhole() {
        val problems = ArrayList<String>()
        val phones = phones(listOf("411x727", "411x769", "411x811", "411x853", "411x895"), listOf(1.3f, 1.5f), listOf(Lang.DE)) +
            phones(listOf("411x853", "411x895"), listOf(2f), listOf(Lang.DE))
        onEach(phones) { p, texts ->
            val name = texts.getValue("padlive_name_2")
            assertTrue(words(name), words(name) == "Acid-303-Loop")
            if (cut(name)) problems += "$p"
        }
        none("« Acid-303-Loop » is cut", problems)
    }

    /**
     * PADC-04: any name, or the line of both takes, cut in a large text fails here, but for [known]: the pads too low for
     * their name when this test was written (« size text: languages=pads »). A name that becomes whole leaves that list.
     */
    private fun nothingNewIsCut(sizes: List<String>, known: String) {
        val allowed = known.trimIndent().lines().flatMap { row ->
            val (phone, names) = row.split(": ")
            names.split(" ").flatMap { n -> n.substringBefore('=').split("/").map { "$phone $it" to n.substringAfter('=').split(",").toSet() } }
        }.toMap()
        val problems = ArrayList<String>()
        onEach(phones(sizes)) { p, texts ->
            val names = texts.filterKeys { it.startsWith("padlive_name_") }
            if (names.size != PadLive.PAGE_SIZE) problems += "$p: ${names.size} names"
            for ((tag, name) in names) if (cut(name) && tag.removePrefix("padlive_name_") !in allowed["$p"].orEmpty()) problems += "$p: ${words(name)}"
            // Standing up, low pads take the line's room: it does not show at all.
            val line = texts["padlive_two_takes"]
            if (if (line == null) p.width > p.height else cut(line)) problems += "$p: the line of both takes"
        }
        none("cut in a large text", problems)
    }

    @Test
    fun aLargeTextCutsNothingNew() = nothingNewIsCut(
        listOf("360x727", "411x853", "640x336", "752x336", "800x387"),
        """
        360x727 1.5: it=0,2,3,7,11 pl/id=7 ar=2,7,11
        360x727 2.0: fr/en/es/pt-BR/de/it/pl=0,2,3,7,11 nl=0,2,3,4,6,7,10,11,12,13 tr=0,2,3,7,9,11,12 id/hi=2,7,11 ar=2,3,7,8,11,13,15 ja=0,2,3,7,11,12 ko/zh-CN=2,7
        640x336 1.3: fr/es/pt-BR/it/tr=0,2,3,7,11 en/nl/id/hi/ar=2,7,11 de=2,3,7,11 pl=0,2,7,11 ja=0,2,3,7,11,12 ko/zh-CN=2,7
        640x336 1.5: fr/es/pt-BR/de/it/pl/tr=0,2,3,7,11 en/nl/hi/ar=2,7,11 id=2,3,7,11 ja=0,2,3,4,7,10,11,12,13 ko/zh-CN=2,7
        640x336 2.0: fr=0,2,3,7,10,11,12,15 en/id=0,2,3,4,7,11,12 nl/de=0,2,3,7,11,12 es/pt-BR=0,2,3,7,11,13 it=0,2,3,4,7,9,11,12,14 pl=0,2,3,4,6,7,9,11,12,14 tr=0,2,3,7,9,11,12 hi=0,2,7,11,12 ar=2,7,11,13 ja=0,1,2,3,4,5,6,7,10,11,12,13,14 ko=2,3,7,11 zh-CN=0,2,3,7
        752x336 1.3: fr/es/pt-BR/it/tr=0,2,3,7,11 en/nl/id/hi/ar=2,7,11 de=2,3,7,11 pl=0,2,7,11 ja=0,2,3,7,11,12 ko/zh-CN=2,7
        752x336 1.5: fr/es/pt-BR/de/it/pl/tr=0,2,3,7,11 en/nl/hi/ar=2,7,11 id=2,3,7,11 ja=0,2,3,4,7,10,11,12,13 ko/zh-CN=2,7
        752x336 2.0: fr/es/pt-BR/de/it/pl/tr=0,2,3,7,11 en/nl/hi=2,7,11 id/ko=2,3,7,11 ar/zh-CN=2,7 ja=0,2,3,4,7,10,11,12,13
        800x387 1.3: de=2
        800x387 1.5: de=2 ar=7
        800x387 2.0: fr/es/pt-BR/it/ja=0,2,3,7,11 en/nl/ar/ko/zh-CN=2,7 de/pl/id=2,7,11 tr=0,2,3,7 hi=7
        """,
    )

    /** The same on a real phone's density (2.625), where one pixel of rounding cuts a name. */
    @Test
    @Config(qualifiers = "w920dp-h1040dp-420dpi")
    fun aLargeTextCutsNothingNewOnAnotherScreen() = nothingNewIsCut(
        listOf("360x727", "411x853", "692x336", "866x387"),
        """
        360x727 1.5: it=0,2,3,7,11 pl/id=7 ar=2,7,11
        360x727 2.0: fr/es/pt-BR/it/pl/tr=0,2,3,7,11 en/nl/id/hi=2,7,11 de=2,3,7,11 ar=2,3,7,11,13,15 ja=0,2,3,7,11,12 ko/zh-CN=2,7
        692x336 1.3: fr/es/pt-BR/it/pl/tr=0,2,3,7,11 en/nl/id/hi/ar=2,7,11 de=2,3,7,11 ja=0,2,3,7,11,12 ko/zh-CN=2,7
        692x336 1.5: fr/es/pt-BR/de/it/pl/tr=0,2,3,7,11 en/nl/hi/ar=2,7,11 id=2,3,7,11 ja=0,2,3,4,7,10,11,12,13 ko/zh-CN=2,7
        692x336 2.0: fr/es/pt-BR/de/it/pl/tr=0,2,3,7,11 en/nl/hi=2,7,11 id=2,3,7,11 ar=7 ja=0,2,3,4,7,10,11,12,13 ko/zh-CN=2,7
        866x387 1.3: de=2
        866x387 1.5: de=2 ar=7
        866x387 2.0: fr/es/pt-BR/it/ja=0,2,3,7,11 en/nl/ar/ko/zh-CN=2,7 de/pl/id=2,7,11 tr=0,2,3,7 hi=7
        """,
    )

    private companion object {
        val BIG = listOf(1.3f, 1.5f, 2f)

        /** Standing up, the languages whose pad words were whole on every phone of the test: getting smaller must not cut them. */
        val WHOLE_WORDS = mapOf(
            1.3f to listOf(Lang.AR, Lang.EN, Lang.HI, Lang.KO, Lang.NL, Lang.ZH_CN),
            1.5f to listOf(Lang.HI, Lang.KO, Lang.ZH_CN),
        )
    }
}
