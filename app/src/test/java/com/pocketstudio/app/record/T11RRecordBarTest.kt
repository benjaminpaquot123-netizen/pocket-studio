package com.pocketstudio.app.record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R. G-3: « En grande police, je lis en entier le bouton qui lance l'enregistrement et celui qui garde la
 * prise » (the Clavier's bar, 360 dp, 130 %). mo17: « Sur chaque carte "Ta prise", "Remettre en rythme" a la même
 * taille », and its neighbours (Garder, Refaire, Enlever; Houden, Opnieuw, Weghalen) with it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RRecordBarTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private var measurer: TextMeasurer? = null

    private fun show(scale: Float, lang: Lang, content: @Composable () -> Unit) {
        RuntimeEnvironment.setFontScale(scale)
        I18n.lang = lang
        compose.setContent {
            measurer = TextMeasurer(LocalFontFamilyResolver.current, LocalDensity.current, LayoutDirection.Ltr)
            PocketStudioTheme { content() }
        }
        compose.waitForIdle()
    }

    private fun layoutUnder(tag: String, index: Int = 0): TextLayoutResult {
        val nodes = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag(tag)),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        val layouts = mutableListOf<TextLayoutResult>()
        nodes[index].config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        return layouts.first()
    }

    /** The size the words are drawn at (the autosize keeps the style's size in layoutInput, the glyphs carry its own). */
    private fun drawnSize(r: TextLayoutResult): Float {
        val text = r.layoutInput.text.text
        val line = text.substring(r.getLineStart(0), r.getLineEnd(0, visibleEnd = true))
        val drawn = r.getLineRight(0) - r.getLineLeft(0)
        val atStyle = measurer!!.measure(line, r.layoutInput.style.copy(lineHeight = TextUnit.Unspecified)).size.width
        return Math.round(r.layoutInput.style.fontSize.value * drawn / atStyle * 2f) / 2f
    }

    /** Read in full: every letter shown, no « … », no word cut in two, at a size that reads (the bar's own words' floor). */
    private fun assertReadInFull(tag: String) {
        val r = layoutUnder(tag)
        val text = r.layoutInput.text.text
        val last = r.lineCount - 1
        val size = drawnSize(r)
        val what = "$tag « ${text.trim()} » (${r.lineCount} lines, ${size} sp)"
        assertFalse("$what: cut with an ellipsis", r.isLineEllipsized(last))
        assertEquals("$what: every letter shown", text.length, r.getLineEnd(last, visibleEnd = true).let { e -> if (e < text.length && text.substring(e).isBlank()) text.length else e })
        assertFalse("$what: a word cut in two", com.pocketstudio.ui.splitsAWord(r, text))
        assertTrue("$what: two lines at most", r.lineCount <= 2)
        assertTrue("$what: drawn big enough to read", size >= 12f)
    }

    @Composable private fun idle() = RecordBar(RecordBarUi(null, tr("Enregistrer ma mélodie"), canKeepPlayed = true, help = com.pocketstudio.ui.Help("?", "?")), RecordBarActions())

    /** « Garder ce que je viens de jouer »: read in full, or (lot REP-T17-MIX) its icon and its word in the row, 48 dp at least. */
    private fun assertKeepSaid() {
        val word = compose.onAllNodes(hasTestTag("keep_word") and hasAnyAncestor(hasTestTag("record_bar")), useUnmergedTree = true)
        if (word.fetchSemanticsNodes().isEmpty()) return assertReadInFull("keep_played")
        word[0].assertIsDisplayed()
        compose.onNodeWithTag("keep_played").assertIsDisplayed().assertContentDescriptionEquals(tr("Garder ce que je viens de jouer"))
            .assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
    }

    @Test fun keysBarAt130() {
        show(1.3f, Lang.FR) { Column(Modifier.padding(16.dp)) { idle() } }
        assertReadInFull("record_start")
        assertKeepSaid()
    }

    @Test fun keysBarAt100() {
        show(1f, Lang.FR) { Column(Modifier.padding(16.dp)) { idle() } }
        assertReadInFull("record_start")
        assertKeepSaid()
    }

    @Composable private fun cards() {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val bar = { t: NoteTakeUi -> RecordBarUi(t, tr("Enregistrer ma mélodie")) }
            RecordBar(bar(NoteTakeUi(TakeSource.KEYS, TakePhase.DONE, notes = 14)), RecordBarActions())
            RecordBar(bar(NoteTakeUi(TakeSource.KEYS, TakePhase.DONE, notes = 14, strength = 0.75f, tuned = true)), RecordBarActions())
            RecordBar(bar(NoteTakeUi(TakeSource.CAPTURE, TakePhase.DONE, notes = 9, hits = 4)), RecordBarActions())
        }
    }

    private fun checkCards(scale: Float, lang: Lang) {
        show(scale, lang) { cards() }
        val sizes = buildMap {
            for (card in 0 until 3) for (tag in listOf("take_keep", "take_in_time", "take_redo")) {
                val r = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)
                    .fetchSemanticsNodes()[card]
                val layouts = mutableListOf<TextLayoutResult>()
                r.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
                put("$card:$tag «${layouts.first().layoutInput.text.text}»", drawnSize(layouts.first()))
            }
        }
        println("CARDS ${lang.code} $scale: $sizes")
        assertTrue("${lang.code} $scale: one size on every « Ta prise » card: $sizes", sizes.values.max() - sizes.values.min() <= 0.5f)
    }

    @Test fun cardsFrench() = checkCards(1f, Lang.FR)
    @Test fun cardsFrenchAt130() = checkCards(1.3f, Lang.FR)
    @Test fun cardsDutch() = checkCards(1f, Lang.NL)
    @Test fun cardsDutchAt130() = checkCards(1.3f, Lang.NL)
}
