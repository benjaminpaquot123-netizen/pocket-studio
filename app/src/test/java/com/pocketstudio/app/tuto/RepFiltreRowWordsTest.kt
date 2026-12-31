package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.splitsAWord
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-FILTRE, S2-3: « En très grande police, je lis « Chapitres » en entier à chaque étape. » The button whole is not
 * enough (« Chapitre », its « s » lost under it): each word of the steps' row, in every language, the step on and done.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class RepFiltreRowWordsTest {
    @get:Rule val compose = createComposeRule()

    @After fun end() { I18n.lang = Lang.FR }

    @Test fun everyWordOfTheRowIsWhole() = wholeRow()
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun everyWordOfTheRowIsWholeOnTheNarrowest() = wholeRow()
    @Test @Config(qualifiers = "w393dp-h852dp-xhdpi") fun everyWordOfTheRowIsWholeOnAPhone() = wholeRow()

    /** In the app at 640 dp the panel leaves the row 31 dp of its 48: the words are still whole there. */
    @Test fun theWordsAreWholeInAPanelShortOfHeight() = wholeRow(rowAt = 31f)

    /** The panel at its shortest keeps only the main button ([few]): « Chapitres » is there too. */
    @Test fun theWordsAreThereWithTheMainButtonAlone() = wholeRow(few = true)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun theWordsAreThereWithTheMainButtonAloneOnTheNarrowest() = wholeRow(few = true)

    /** Every main button beside the three: the key's way, « J'ai compris » or « C'est fait », the example. */
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun everyMainButtonKeepsItsWordsWhole() {
        val all = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro)
        fun find(what: String, p: (com.pocketstudio.model.tuto.TutoStep) -> Boolean): Pair<Int, Int> {
            all.forEachIndexed { c, ch -> ch.steps.forEachIndexed { i, x -> if (p(x)) return c to i } }
            throw AssertionError("no step: $what")
        }
        at = listOf(
            find("key") { it.spot == TutoController.KEY_SPOT },
            find("mark") { it.spot.isEmpty() && it.manual },
            find("listen") { it.spot.isEmpty() && !it.manual && it.listen.isNotEmpty() },
        )
        wholeRow(few = true)
    }

    private var at = listOf(8 to 0)

    private fun wholeRow(rowAt: Float = 48f, few: Boolean = false) {
        val short = rowAt < 48f
        val chapters = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro)
        var where0 by mutableStateOf(at.first())
        fun ui(done: Boolean): TutoUi { val (c, i) = where0; val step = chapters[c].steps[i]; return TutoUi(TutoProgress("acid_techno", TutoLevel.Pro, done = if (done) setOf(step.id) else emptySet(), current = step.id), chapters, c, i) }
        var lang by mutableStateOf(Lang.FR)
        var scale by mutableStateOf(1f)
        var done by mutableStateOf(false)
        var most by mutableStateOf(androidx.compose.ui.unit.Dp.Unspecified)
        var tall = 0f
        compose.setContent {
            val d = LocalDensity.current
            key(lang, scale, done, where0) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme { Column(Modifier.padding(horizontal = 14.dp)) {
                        Column(Modifier.heightIn(max = most).onSizeChanged { tall = it.height / d.density }) {
                            ActionBar(ui(done), true, TutoActions(), false, false, false, few = few, headGone = true)
                        }
                    } }
                }
            }
        }
        val wrong = ArrayList<String>()
        var judged = 0
        for (w in at) for (l in Lang.entries) for (s in listOf(1f, 1.3f, 1.5f, 2f)) for (f in listOf(false, true)) {
            if (short && s < 1.5f) continue
            I18n.lang = l
            lang = l
            scale = s
            done = f
            where0 = w
            most = androidx.compose.ui.unit.Dp.Unspecified
            compose.waitForIdle()
            // The panel is lowered until its row has [rowAt] dp, as it has in the app at 640 dp.
            fun row() = compose.onAllNodes(hasTestTag("tuto_chapters"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let { it.size.height / 2f } ?: 0f
            while (short && row() > rowAt) { most = (tall - 2f).dp; compose.waitForIdle() }
            // The main button beside the three: its words whole too.
            if (few) compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().forEach { x ->
                val r = ArrayList<TextLayoutResult>()
                x.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
                r.forEach { if (splitsAWord(it, it.layoutInput.text.text)) wrong += "${l.code} ${(s * 100).toInt()} % ${if (f) "done" else "on"}: « ${it.layoutInput.text.text} » cut inside a word (${x.size})"
                    if (it.multiParagraph.didExceedMaxLines || (0 until it.lineCount).any(it::isLineEllipsized)) wrong += "${l.code} ${(s * 100).toInt()} % ${if (f) "done" else "on"}: « ${it.layoutInput.text.text} » has lost words (${x.size})" }
            }
            for (tag in listOf("tuto_prev", "tuto_chapters", "tuto_next")) {
                val n = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                val where = "${l.code} ${(s * 100).toInt()} % ${if (f) "done" else "on"} $tag"
                if (n == null) { if (tag != "tuto_next" || !f) wrong += "$where: absent"; continue }
                val laid = ArrayList<Pair<SemanticsNode, TextLayoutResult>>()
                fun gather(x: SemanticsNode) {
                    val r = ArrayList<TextLayoutResult>()
                    x.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
                    r.forEach { laid += x to it }
                    x.children.forEach(::gather)
                }
                gather(n)
                if (laid.isEmpty()) wrong += "$where: no word"
                for ((x, r) in laid) {
                    val text = r.layoutInput.text.text
                    if (short) judged++
                    if (splitsAWord(r, text)) wrong += "$where: « $text » cut inside a word"
                    val widest = (0 until r.lineCount).maxOf { r.getLineRight(it) - r.getLineLeft(it) }
                    if (widest > n.boundsInRoot.width + 1f) wrong += "$where: « $text » wider than its button"
                    // The word's foot, where it stands under or beside its arrow.
                    val foot = x.positionInRoot.y - n.positionInRoot.y + r.getLineBottom(r.lineCount - 1)
                    if (foot > n.size.height + 1f) wrong += "$where: « $text » cut at its foot ($foot in ${n.size.height})"
                }
            }
        }
        if (short) assertTrue("only $judged words judged", judged >= 60)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
