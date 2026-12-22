package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REP-BARRES, the words of the two bars, as laid out for real.
 * TUTOB-63: « À 200 %, 360 dp, je lis la lettre de la partie en entier dans la barre du haut, jamais « … ». »
 * L-C6: « À 200 %, les noms de la barre du bas ont tous la même taille. »
 * SEA-71: « Néerlandais, petit téléphone, barre du pouce : « Annuler » s'écrit à la taille de ses voisins. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w480dp-h900dp-xxhdpi")
class RepBarresBarsTest {
    @get:Rule val compose = createComposeRule()

    private data class Case(val width: Int, val font: Float, val scene: Int = 1, val lang: Lang = Lang.FR, val simple: Boolean = true)

    private var case by mutableStateOf(Case(360, 2f))

    @After fun back() { I18n.lang = Lang.FR }

    private fun laidOut(n: SemanticsNode): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f

    private fun content(bar: @androidx.compose.runtime.Composable (Case) -> Unit) = compose.setContent {
        val d = LocalDensity.current
        measurer = androidx.compose.ui.text.rememberTextMeasurer()
        CompositionLocalProvider(LocalDensity provides Density(d.density, case.font)) {
            PocketStudioTheme { Box(Modifier.width(case.width.dp)) { androidx.compose.runtime.key(case) { bar(case) } } }
        }
    }

    @Test fun thePartsLetterReadsWholeAt200() {
        val titles = List(14) { "${('A' + it)} · Refrain" }
        content { c ->
            TopBar(TopBarUi("Mon morceau de dubstep", playing = false, canUndo = true, canRedo = true, saved = true, mode = c.simple, scene = SceneChipUi(c.scene, titles, emptySet())), TopBarActions(more = {}))
        }
        var seen = 0
        for (font in listOf(1f, 1.3f, 2f)) for (scene in listOf(1, 12)) for (simple in listOf(true, false)) {
            case = Case(360, font, scene, simple = simple)
            compose.waitForIdle()
            compose.onAllNodes(hasTestTag("top_scene_text"), useUnmergedTree = true).fetchSemanticsNodes().forEach {
                seen++
                val l = laidOut(it)
                assertTrue("$case: « ${l.layoutInput.text} » is cut (${l.size}, needs ${l.multiParagraph.intrinsics.maxIntrinsicWidth})", !cut(l))
            }
        }
        assertTrue("no part's chip was ever shown", seen > 0)
    }

    /** The words of the thumb's bar (not the tempo's number): the word, its size in sp as laid out, whether it is cut. */
    private fun words(): List<Triple<String, Float, Boolean>> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag("thumb_bar")) and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().map(::laidOut).filter { l -> l.layoutInput.text.text.any { it.isLetter() } }
            .map { Triple(it.layoutInput.text.text, drawnSize(it), cut(it)) }

    /** A word set smaller to fit still says 11 sp in its style: the size drawn is told by its width, next to the same word at 11 sp. */
    private fun drawnSize(l: TextLayoutResult): Float {
        val full = measurer.measure(l.layoutInput.text, l.layoutInput.style.copy(fontSize = 11.sp), softWrap = false, density = l.layoutInput.density).multiParagraph.intrinsics.maxIntrinsicWidth
        return 11f * l.multiParagraph.intrinsics.maxIntrinsicWidth / full
    }

    private lateinit var measurer: androidx.compose.ui.text.TextMeasurer

    private fun thumb() = content { c ->
        ThumbBar(
            ThumbBarUi(playing = false, canUndo = true, canRedo = true, tempoBpm = 128, redoAlways = true),
            ThumbBarActions(undo = {}, redo = {}, togglePlay = {}, tempo = {}, more = if (c.simple) ({}) else null, share = {}),
        )
    }

    @Test fun theThumbBarsWordsAllHaveTheSameSize() {
        thumb()
        val wrong = mutableListOf<String>()
        for (lang in Lang.entries) for (width in listOf(320, 360, 411)) for (font in listOf(1f, 1.3f, 2f)) for (simple in listOf(true, false)) {
            I18n.lang = lang
            case = Case(width, font, lang = lang, simple = simple)
            compose.waitForIdle()
            val w = words()
            assertEquals("$case: $w", 5, w.size)
            println("THUMB ${lang.code} $width ${font}x simple=$simple: ${w.joinToString { "${it.first} ${"%.1f".format(it.second)}${if (it.third) " CUT" else ""}" }}")
            if (w.maxOf { it.second } - w.minOf { it.second } > 0.35f || w.any { it.third }) wrong += "$case: $w"
        }
        assertTrue("${wrong.size} bars with uneven or cut words, ${wrong.take(6)}", wrong.isEmpty())
    }

    @Test fun theDutchUndoIsAsShortAsItsNeighbours() {
        I18n.lang = Lang.NL
        thumb()
        for (simple in listOf(true, false)) {
            case = Case(360, 1f, lang = Lang.NL, simple = simple)
            compose.waitForIdle()
            words().forEach { (word, size, cut) -> assertTrue("$case: « $word » at $size sp, cut $cut", size >= 9.5f && !cut) }
        }
        compose.onNodeWithTag("thumb_undo").assertExists()
    }
}
