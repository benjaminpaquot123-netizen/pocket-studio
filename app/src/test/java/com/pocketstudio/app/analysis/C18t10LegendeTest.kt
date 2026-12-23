package com.pocketstudio.app.analysis

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-10, C18-remix-167: the spectrum's legend stands under its bars, whatever the language. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
class C18t10LegendeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { I18n.lang = Lang.FR }

    private fun node(tag: String): SemanticsNode = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { PocketStudioTheme { content() } }
        compose.waitForIdle()
    }

    /** The first word of the legend (the lows) is on the side of the first bars: the left, whatever the language. */
    private fun assertLowsOnTheLeft() {
        val out = mutableListOf<TextLayoutResult>()
        node("spectrum_legend").config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        val t = out.single()
        val lows = t.getBoundingBox(0).left
        val highs = t.getBoundingBox(t.layoutInput.text.length - 1).left
        assertTrue("« ${t.layoutInput.text} » : lows at $lows px, highs at $highs px", lows < highs)
    }

    private fun spectrum(lang: Lang, way: LayoutDirection) {
        I18n.lang = lang
        show { CompositionLocalProvider(LocalLayoutDirection provides way) { SpectrumView(FloatArray(40) { -20f - it }) } }
    }

    @Test
    fun inArabicTheLegendOfTheSpectrumFollowsItsBars() { spectrum(Lang.AR, LayoutDirection.Rtl); assertLowsOnTheLeft() }

    @Test
    fun inFrenchTheLegendOfTheSpectrumFollowsItsBars() { spectrum(Lang.FR, LayoutDirection.Ltr); assertLowsOnTheLeft() }

    /** The word itself, not only the order: it starts at the lowest bars, not at the other end of the line. */
    @Test
    fun inArabicTheLowsAreUnderTheLowestBars() {
        spectrum(Lang.AR, LayoutDirection.Rtl)
        val legend = node("spectrum_legend")
        val out = mutableListOf<TextLayoutResult>()
        legend.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        val bars = node("spectrum").boundsInRoot
        val lows = legend.boundsInRoot.left + out.single().getBoundingBox(0).right - bars.left
        assertTrue("the lows end at $lows px of ${bars.width}", lows < bars.width / 3)
    }
}
