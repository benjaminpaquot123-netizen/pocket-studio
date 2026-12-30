package com.pocketstudio.app.analysis

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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

/** Lot P-06, V2-200: « Je regarde le spectre : chaque mot est sous sa zone. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06LegendeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private var lang by mutableStateOf(Lang.FR)

    /**
     * Where a sound of [hz] is drawn, from 0 (left) to 1: [Spectrum.bands] goes from 30 Hz to 18 kHz, each bar as many times
     * higher than the one before it.
     */
    private fun at(hz: Double): Double = kotlin.math.ln(hz / 30.0) / kotlin.math.ln(18000.0 / 30.0)

    /** The lows up to 250 Hz, the highs from 4 kHz: each word's middle falls in its own zone, in every language, in big text too. */
    @Test
    fun eachWordIsUnderItsZone() {
        val wrong = ArrayList<String>()
        var font by mutableStateOf(1f)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font), LocalLayoutDirection provides com.pocketstudio.ui.layoutDirectionOf(lang.rtl)) {
                PocketStudioTheme { key(lang) { SpectrumView(FloatArray(40) { -20f - it }) } }
            }
        }
        for (f in listOf(1f, 1.3f, 2f)) for (l in Lang.entries) {
            I18n.lang = l
            lang = l
            font = f
            compose.waitForIdle()
            val bars = compose.onNodeWithTag("spectrum", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val zones = listOf(tr("Graves") to 0.0..at(250.0), tr("Médiums") to at(250.0)..at(4000.0), tr("Aigus") to at(4000.0)..1.0)
            for ((word, zone) in zones) {
                val nodes = compose.onAllNodesWithText(word, useUnmergedTree = true).fetchSemanticsNodes()
                if (nodes.size != 1) { wrong += "$l × $f: « $word » is written ${nodes.size} times on its own"; continue }
                val got = ArrayList<TextLayoutResult>()
                nodes[0].config[SemanticsActions.GetTextLayoutResult].action?.invoke(got)
                val r = got.single()
                val middle = (nodes[0].boundsInRoot.left + (r.getLineLeft(0) + r.getLineRight(0)) / 2 - bars.left) / bars.width
                if (middle !in zone) wrong += "$l × $f: « $word » at $middle, its zone is $zone"
                if (r.lineCount > 1 || r.isLineEllipsized(0) || r.getLineRight(0) - r.getLineLeft(0) > r.size.width + 1f) wrong += "$l × $f: « $word » is cut"
            }
        }
        assertTrue("${wrong.size}:\n${wrong.take(20).joinToString("\n")}", wrong.isEmpty())
    }

    /** The legend stands in a card of the Mix, and in a bigger interface: no word of it loses an end, and the three are the same size. */
    @Test
    fun noWordIsCutInTheMixCard() {
        val wrong = ArrayList<String>()
        var font by mutableStateOf(1f)
        var room by mutableStateOf(328)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font), LocalLayoutDirection provides com.pocketstudio.ui.layoutDirectionOf(lang.rtl)) {
                PocketStudioTheme { key(lang) { SpectrumView(FloatArray(40) { -20f - it }, Modifier.width(room.dp)) } }
            }
        }
        for (w in listOf(328, 304, 221)) for (f in listOf(1f, 1.3f, 2f)) for (l in Lang.entries) {
            I18n.lang = l
            lang = l
            font = f
            room = w
            compose.waitForIdle()
            val seen = listOf(tr("Graves"), tr("Médiums"), tr("Aigus")).map { word ->
                val got = ArrayList<TextLayoutResult>()
                compose.onAllNodesWithText(word, useUnmergedTree = true).fetchSemanticsNodes().single().config[SemanticsActions.GetTextLayoutResult].action?.invoke(got)
                got.single()
            }
            // The word's own width, before any limit: the layout read back is never wider than its place.
            for (r in seen) if (r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f) wrong += "$l, $w dp × $f: « ${r.layoutInput.text} » needs ${r.multiParagraph.maxIntrinsicWidth} px and has ${r.size.width}"
            if (seen.map { it.layoutInput.style.fontSize.value }.toSet().size != 1) wrong += "$l, $w dp × $f: ${seen.map { it.layoutInput.style.fontSize }}"
        }
        assertTrue("${wrong.size}:\n${wrong.take(20).joinToString("\n")}", wrong.isEmpty())
    }
}
