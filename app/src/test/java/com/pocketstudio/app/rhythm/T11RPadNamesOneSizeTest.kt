package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.model.Project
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

/**
 * Tour 11, lot R, MISC-19 + A4-L8 (« "Claquement de mains" a la taille de ses voisins », « "Trommelrand" est à la même
 * taille que les autres pads »): on a 360 dp phone with the phone's font at 130 %, the sixteen pads' names share one
 * size, the Mode simple's everyday names in French and the Dutch ones alike.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RPadNamesOneSizeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    private fun sizes(lang: Lang, everyday: Boolean): Map<String, Float> {
        RuntimeEnvironment.setFontScale(1.3f)
        I18n.lang = lang
        I18n.everyday = everyday
        var measurer: TextMeasurer? = null
        compose.setContent {
            measurer = TextMeasurer(LocalFontFamilyResolver.current, LocalDensity.current, LayoutDirection.Ltr)
            PocketStudioTheme {
                RhythmScreen(project = Project(), transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
        val out = LinkedHashMap<String, Float>()
        for (lane in 0 until 16) {
            val nodes = compose.onAllNodes(
                SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag("pad_$lane")),
                useUnmergedTree = true,
            ).fetchSemanticsNodes()
            val n = nodes.first()
            val layouts = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val r = layouts.first()
            // The size the name is drawn at: its first line's width against the same words laid out at the style's size
            // (the autosize keeps the style's size in layoutInput, the glyphs carry the one it chose).
            val text = r.layoutInput.text.text
            val line = text.substring(r.getLineStart(0), r.getLineEnd(0, visibleEnd = true))
            val drawn = r.getLineRight(0) - r.getLineLeft(0)
            val atStyle = measurer!!.measure(line, r.layoutInput.style.copy(lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified)).size.width
            out[text] = Math.round(r.layoutInput.style.fontSize.value * drawn / atStyle * 2f) / 2f
        }
        return out
    }

    private fun check(lang: Lang, everyday: Boolean) {
        val s = sizes(lang, everyday)
        println("SIZES ${lang.code}: $s")
        // One size, read back from whole pixels: half a point of slack.
        assertTrue("${lang.code}: one size for every pad's name: $s", s.values.max() - s.values.min() <= 0.5f)
    }

    @Test fun simpleFrenchAt130() = check(Lang.FR, everyday = true)

    @Test fun dutchAt130() = check(Lang.NL, everyday = false)

    @Test fun simpleDutchAt130() = check(Lang.NL, everyday = true)
}
