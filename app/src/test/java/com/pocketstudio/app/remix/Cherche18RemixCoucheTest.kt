package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.analysis.SpectrumView
import com.pocketstudio.app.record.RecordChoiceDialog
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

/**
 * CHERCHE-18, zone remix, pass 43: the two questions of the zone with the phone lying down (docs/DESIGN.md, rule 22),
 * at the normal text size, and the spectrum's legend in Arabic.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
class Cherche18RemixCoucheTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { I18n.lang = Lang.FR }

    private val screen: Rect
        get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.let {
            Rect(0f, 0f, it.widthPixels.toFloat(), it.heightPixels.toFloat())
        }

    private fun node(tag: String): SemanticsNode = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    private fun scrolls(tag: String): Boolean {
        var n: SemanticsNode? = node(tag)
        while (n != null) {
            if (n.config.contains(SemanticsActions.ScrollBy)) return true
            n = n.parent
        }
        return false
    }

    /** [tag] can be seen whole, at least [least] dp high, scrolling to it when something scrolls. */
    private fun assertReached(tag: String, least: Int) {
        if (scrolls(tag)) compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo()
        compose.waitForIdle()
        val n = node(tag)
        val seen = n.boundsInWindow.intersect(screen)
        val dp = seen.height / n.layoutInfo.density.density
        assertTrue("« $tag » : $dp dp seen of the $least dp it needs, scrolls: ${scrolls(tag)}", dp >= least - 1)
    }

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { PocketStudioTheme { content() } }
        compose.waitForIdle()
    }

    private fun pads() = show { PadPickDialog(List(16) { "Son ${it + 1}" }, {}, {}) }

    private fun record(acid: Boolean) =
        show { RecordChoiceDialog(keys = {}, pads = {}, mic = {}, dismiss = {}, acid = if (acid) ({}) else null) }

    @Test
    fun lyingDownTheLastPadCanBeChosen() { pads(); assertReached("pad_pick_15", 52) }

    @Test
    fun lyingDownTheFirstPadCanBeChosen() { pads(); assertReached("pad_pick_0", 52) }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheLastPadCanBeChosen() { pads(); assertReached("pad_pick_15", 52) }

    @Test
    fun lyingDownTheCountInOfTheRecordQuestionIsWhole() { record(acid = false); assertReached("record_count_in", 48) }

    @Test
    fun lyingDownTheChoiceOfThe303IsWhole() { record(acid = true); assertReached("record_choice_acid", 52) }

    /** Whole, and on nobody else's place. */
    private fun assertCountInAlone() {
        assertReached("record_count_in", 48)
        val mine = node("record_count_in").boundsInWindow
        for (other in listOf("record_choice_mic", "record_choice_keys", "record_choice_pads", "record_choice_acid", "record_choice_cancel")) {
            val o = node(other).boundsInWindow
            assertTrue("« record_count_in » $mine lies on « $other » $o", mine.intersect(o).let { it.width <= 1f || it.height <= 1f })
        }
    }

    @Test
    fun lyingDownTheCountInBelowThe303HasItsOwnPlace() { record(acid = true); assertCountInAlone() }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheCountInBelowThe303HasItsOwnPlace() { record(acid = true); assertCountInAlone() }

    @Test
    fun lyingDownTheMicrophoneIsWhole() { record(acid = true); assertReached("record_choice_mic", 52) }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheRecordQuestionIsWhole() {
        record(acid = true)
        assertReached("record_choice_acid", 52)
        assertReached("record_count_in", 48)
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
}
