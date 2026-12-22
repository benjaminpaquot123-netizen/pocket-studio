package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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

/** Lot REP-TUTO-5, the panel and the grid's line: T12-15, T12-63, TUTOA-38. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class RepTuto5PanelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR; TutoHints.reset() }

    private var lang by mutableStateOf(Lang.FR)
    private var ui by mutableStateOf<TutoUi?>(null)
    private lateinit var measurer: TextMeasurer

    private fun layouts(n: SemanticsNode): List<TextLayoutResult> =
        mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }

    private fun textsUnder(tag: String): List<Pair<SemanticsNode, TextLayoutResult>> =
        compose.onAllNodes((hasAnyAncestor(hasTestTag(tag)) or hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> layouts(n).map { n to it } }

    /** Not [TextLayoutResult.hasVisualOverflow]: the layout told by the semantics is laid again wider than the text drawn, always « over ». */
    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any(l::isLineEllipsized) ||
        l.multiParagraph.intrinsics.minIntrinsicWidth > l.size.width + 1f

    private fun read(l: TextLayoutResult) = l.layoutInput.text.text.replace("\uFEFF", "").replace('\u00A0', ' ')

    /** T12-15: the step says « Copier sur les mesures suivantes »; the grid's button bears the same words, whole, in every language. */
    @Test
    fun theGridsCopyButtonBearsTheStepsWords() {
        compose.setContent {
            key(lang) { PocketStudioTheme { Box(Modifier.width(296.dp)) { TutoGridLine(bar = 0, bars = 4, pad = "Kick", here = 0, elsewhere = null, go = {}, copy = {}) } } }
        }
        val wrong = mutableListOf<String>()
        for (l in Lang.entries) {
            I18n.lang = l
            lang = l
            compose.waitForIdle()
            val button = textsUnder("tuto_grid_copy").map { it.second }
            val said = button.joinToString(" ", transform = ::read)
            if (said != tr("Copier sur les mesures suivantes")) wrong += "${l.code}: « $said »"
            if (button.any(::cut)) wrong += "${l.code}: cut"
            // The line beside it names no button that is not there (« Copier » remplit la suite).
            val line = textsUnder("tuto_grid_line").map { read(it.second) }.filter { it != said }
            if (line.any { t -> t.any { it in "«»“”„「」『』" } }) wrong += "${l.code}: the line quotes another name: $line"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** T12-63: zh-CN at 100 %: the first character of every text of the panel is whole, inside its box and its window. */
    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun theFirstChineseCharacterIsWhole() {
        I18n.lang = Lang.ZH_CN
        lang = Lang.ZH_CN
        compose.setContent {
            val u = ui ?: return@setContent
            key(u) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth())
                        TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true, ceiling = 420.dp)
                        Box(Modifier.fillMaxWidth().height(56.dp))
                    }
                }
            }
        }
        val wrong = LinkedHashSet<String>()
        var seen = 0
        for (style in listOf("techno", "deep_house", "trap")) for (level in TutoLevel.values()) {
            val target = TutoTarget.of(style)!!
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            var p = target.blank()
            for ((c, chapter) in chapters.withIndex()) for ((i, s) in chapter.steps.withIndex()) {
                ui = TutoUi(TutoProgress(style, level, current = s.id), chapters, c, i, need = TutoChecks.need(s, p, target))
                compose.waitForIdle()
                for ((n, t) in textsUnder("tuto_panel")) {
                    val first = t.layoutInput.text.text.indexOfFirst { it != '\uFEFF' && !it.isWhitespace() }
                    if (first < 0) continue
                    seen++
                    // A centred text is told on a paragraph wider than the box it is drawn in: back to that box.
                    val aside = if (t.layoutInput.style.textAlign == TextAlign.Center) (t.multiParagraph.width - t.size.width) / 2f else 0f
                    val box = t.getBoundingBox(first).translate(-aside, 0f)
                    val shown = n.boundsInWindow
                    val at = n.positionInWindow
                    if (box.width <= 0f || box.left < -1f || box.right > t.size.width + 1f || (shown.height > 0f && at.x + box.left < shown.left - 1f))
                        wrong += "$style ${s.id}: « ${read(t).take(12)} » $box in ${t.size}, shown $shown, at $at"
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
        }
        assertTrue("only $seen texts", seen > 500)
        assertTrue("${wrong.size}:\n" + wrong.take(20).joinToString("\n"), wrong.isEmpty())
    }

    /** TUTOA-38, settled: « Hoofdstukken » may be smaller than « Kapitel » (the title keeps its room), but it is whole and readable. */
    @Test
    fun theChaptersLabelIsAWholeWordInEveryLanguage() {
        val chapters = TutoCourse.of("deep_house")!!.chaptersFor(TutoLevel.Facile)
        var scale by mutableStateOf(1f)
        var folded by mutableStateOf(false)
        compose.setContent {
            val d = LocalDensity.current
            measurer = rememberTextMeasurer()
            key(lang, scale, folded) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("deep_house", TutoLevel.Facile, current = chapters[0].steps[0].id), chapters, 0, 0, open = !folded), canShow = true, actions = TutoActions(), reducedMotion = true)
                    }
                }
            }
        }
        val wrong = mutableListOf<String>()
        for (f in listOf(1f, 1.3f, 2f)) for (closed in listOf(false, true)) for (l in Lang.entries) {
            I18n.lang = l
            lang = l; scale = f; folded = closed
            compose.waitForIdle()
            val t = textsUnder("tuto_chapters").single().second
            val full = measurer.measure(t.layoutInput.text, t.layoutInput.style.copy(fontSize = 11.sp), softWrap = false, maxLines = 1, density = Density(t.layoutInput.density.density, 1f)).multiParagraph.intrinsics.maxIntrinsicWidth
            // In sp of 100 % (labelSmall: 12).
            val drawn = 11f * t.multiParagraph.intrinsics.maxIntrinsicWidth / full
            val cut = t.multiParagraph.intrinsics.maxIntrinsicWidth > t.size.width + 1f
            println("CHAPTERS ${l.code} $f folded=$closed: ${read(t)} $drawn cut=$cut")
            // Settled (docs/decisions/rep-tuto-5.md): the whole word and the title's room before the same size. Only
            // « Hoofdstukken » is smaller at 100 %, and no language ever goes under 8.8 sp.
            val least = if (f == 1f && l.code != "nl") 12f * 0.95f else 8.8f
            if (cut || drawn < least) wrong += "${l.code} $f folded=$closed: « ${read(t)} » $drawn, cut $cut"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
