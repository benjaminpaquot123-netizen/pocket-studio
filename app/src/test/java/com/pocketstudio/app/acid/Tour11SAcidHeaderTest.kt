package com.pocketstudio.app.acid

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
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
 * Tour 11, mo20 (annex 4 M7, « LIGNE DE / BASSE · BASE / DO » on three lines, « 3 », « ( » cut at the card's edge):
 * « En grande police, l'en-tête d'Acid tient sur une ligne et ses rangées montrent la suite. » In each language, at
 * Réglages › Taille 130 % and at the phone's font 200 %: the « Ligne de basse » title is one line, and every chip of
 * the Longueur and Mesure rows stands whole inside the grid (none hidden past the edge).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11SAcidHeaderTest {
    @get:Rule val compose = createComposeRule()

    @After fun reset() { I18n.lang = Lang.FR; RuntimeEnvironment.setFontScale(1f) }

    private fun problems(uiScale: Float): List<String> {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            AcidScreen(AcidPattern(length = 32), playing = false, currentStep = -1, selected = 0, actions = AcidActions())
                        }
                    }
                }
            }
        }
        val out = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val title = tr("Ligne de basse · base %s", "Do").substringBefore(" ").uppercase(l.locale)
            val heads = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading), useUnmergedTree = true).fetchSemanticsNodes()
                .filter { n -> n.config.getOrElseNullable(SemanticsProperties.Text) { null }?.any { it.text.uppercase(l.locale).startsWith(title) } == true }
            if (heads.isEmpty()) out += "${l.code}: no « $title » title"
            heads.forEach { n ->
                val layout = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
                if (layout.lineCount != 1) out += "${l.code}: « ${layout.layoutInput.text} » on ${layout.lineCount} lines"
            }
            fun bounds(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().maxByOrNull { it.boundsInRoot.top }?.boundsInRoot
            val first = bounds("acid_step_0")!!
            val last = bounds("acid_step_7")!!
            val lo = minOf(first.left, last.left) - 1f
            val hi = maxOf(first.right, last.right) + 1f
            for (tag in listOf("acid_bars_1", "acid_bars_2", "acid_bars_4", "acid_page_0", "acid_page_1", "acid_copy_page")) {
                val b = bounds(tag)
                if (b == null) out += "${l.code}: $tag missing"
                else if (b.left < lo || b.right > hi) out += "${l.code}: $tag at ${b.left}..${b.right}, the grid ${lo}..${hi}"
            }
        }
        return out
    }

    @Test
    @Config(qualifiers = "w411dp-h1700dp-xxhdpi")
    fun wholeAtTaille130() {
        val p = problems(1.3f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h1700dp-xxhdpi", fontScale = 2f)
    fun wholeWithThePhonesFontAt200() {
        val p = problems(1f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
