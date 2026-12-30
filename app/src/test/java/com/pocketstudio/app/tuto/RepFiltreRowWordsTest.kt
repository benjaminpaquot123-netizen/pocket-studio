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
    @Test @Config(qualifiers = "w393dp-h852dp-xhdpi") fun everyWordOfTheRowIsWholeOnAPhone() = wholeRow()

    /** In the app at 640 dp the panel leaves the row 31 dp of its 48: the words are still whole there. */
    @Test fun theWordsAreWholeInAPanelShortOfHeight() = wholeRow(rowAt = 31f)

    private fun wholeRow(rowAt: Float = 48f) {
        val short = rowAt < 48f
        val chapters = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro)
        val step = chapters[8].steps[0]
        fun ui(done: Boolean) = TutoUi(TutoProgress("acid_techno", TutoLevel.Pro, done = if (done) setOf(step.id) else emptySet(), current = step.id), chapters, 8, 0)
        var lang by mutableStateOf(Lang.FR)
        var scale by mutableStateOf(1f)
        var done by mutableStateOf(false)
        var most by mutableStateOf(androidx.compose.ui.unit.Dp.Unspecified)
        var tall = 0f
        compose.setContent {
            val d = LocalDensity.current
            key(lang, scale, done) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme { Column(Modifier.padding(horizontal = 14.dp)) {
                        Column(Modifier.heightIn(max = most).onSizeChanged { tall = it.height / d.density }) {
                            ActionBar(ui(done), true, TutoActions(), false, false, false, headGone = true)
                        }
                    } }
                }
            }
        }
        val wrong = ArrayList<String>()
        var judged = 0
        for (l in Lang.entries) for (s in listOf(1.3f, 2f)) for (f in listOf(false, true)) {
            // The step done has its filled way on in the row, 48 dp of its own: never this short in the app.
            if (short && (f || s < 2f)) continue
            I18n.lang = l
            lang = l
            scale = s
            done = f
            most = androidx.compose.ui.unit.Dp.Unspecified
            compose.waitForIdle()
            // The panel is lowered until its row has [rowAt] dp, as it has in the app at 640 dp.
            fun row() = compose.onAllNodes(hasTestTag("tuto_chapters"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let { it.size.height / 2f } ?: 0f
            while (short && row() > rowAt) { most = (tall - 2f).dp; compose.waitForIdle() }
            for (tag in listOf("tuto_prev", "tuto_chapters", "tuto_next")) {
                val n = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                val where = "${l.code} ${(s * 100).toInt()} % ${if (f) "done" else "on"} $tag"
                if (n == null) { if (tag == "tuto_chapters") wrong += "$where: absent"; continue }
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
                    // Short words keep the ordinary buttons (« ‹ Önceki »): one line at the reader's size, its box 6 dp
                    // over the row, its letters inside. Only the row of smaller words is judged short of height.
                    if (short && text != text.trim()) continue
                    if (short) judged++
                    if (splitsAWord(r, text)) wrong += "$where: « $text » cut inside a word"
                    val widest = (0 until r.lineCount).maxOf { r.getLineRight(it) - r.getLineLeft(it) }
                    if (widest > n.boundsInRoot.width + 1f) wrong += "$where: « $text » wider than its button"
                    if (r.getLineBottom(r.lineCount - 1) > n.boundsInRoot.height || x.boundsInRoot.height < x.size.height - 1) wrong += "$where: « $text » taller than its button (${r.getLineBottom(r.lineCount - 1)} in ${n.boundsInRoot.height})"
                }
            }
        }
        if (short) assertTrue("only $judged words judged", judged >= 12)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
