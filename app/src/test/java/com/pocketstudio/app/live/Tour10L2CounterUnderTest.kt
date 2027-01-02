package com.pocketstudio.app.live

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, LIVE-200 (tour 9, L10's rest): in the Live at 200 %, the counter's subtitle (« mesure », « Arrêté ») stayed
 * whole only by shrinking to a speck. Acceptance: « Dans le Live à 200 %, le sous-titre du compteur se lit en entier »:
 * whole, never cut, and drawn bigger than at 100 % (at least [READABLE] dp), in every language, played or stopped.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class Tour10L2CounterUnderTest(private val lang: Lang, private val playing: Boolean) {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun backToFrench() {
        I18n.lang = Lang.FR
    }

    private fun counterTexts(): List<Pair<SemanticsNode, TextLayoutResult>> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).mapNotNull { n ->
                var up: SemanticsNode? = n
                var tag: String? = null
                while (up != null && tag == null) { tag = up.config.getOrNull(SemanticsProperties.TestTag); up = up.parent }
                if (tag != "live_counter") return@mapNotNull null
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                results.firstOrNull()?.let { n to it }
            }

    private fun subtitleAt200(): String? {
        I18n.lang = lang
        var measurer: TextMeasurer? = null
        var style: TextStyle? = null
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(d.density, 2f),
                LocalLayoutDirection provides if (lang == Lang.AR) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                PocketStudioTheme {
                    measurer = rememberTextMeasurer()
                    style = MaterialTheme.typography.labelSmall
                    LiveScreen(
                        LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0, 0), clock = if (playing) 37 else -1, playing = playing),
                        LiveActions(),
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("live_counter").fetchSemanticsNode()
        val texts = counterTexts()
        if (texts.size < 2) return "$lang: the counter's two lines not found (${texts.size})"
        val (n, t) = texts.last()
        val word = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
        val wide = (0 until t.lineCount).maxOfOrNull { t.getLineRight(it) - t.getLineLeft(it) } ?: 0f
        val cut = t.multiParagraph.didExceedMaxLines || (0 until t.lineCount).any { t.isLineEllipsized(it) } ||
            t.multiParagraph.height > t.size.height + 0.5f || wide > t.size.width + 0.5f ||
            n.boundsInRoot.height < 0.9f * n.size.height || n.boundsInRoot.width < 0.9f * n.size.width
        // FitText shrinks the drawn size without changing the style: the word's drawn width is compared with its width
        // set at the readable size (READABLE dp: READABLE / 2 sp at 200 %).
        val full = measurer!!.measure(word.orEmpty(), style!!.copy(fontSize = (READABLE / 2f).sp, letterSpacing = 0.sp), density = t.layoutInput.density)
        val dp = READABLE * wide / full.size.width
        return when {
            cut -> "$lang « $word »: cut ($wide px wide in ${t.size.width}, ${t.multiParagraph.height} px of lines in ${t.size.height})"
            dp < READABLE * 0.97f -> "$lang « $word »: drawn at about $dp dp (under $READABLE)"
            else -> null
        }
    }

    @Test fun theCountersSubtitleReadsWholeAt200() {
        val bad = subtitleAt200()
        assertTrue("Live, 360 dp, 200 %, ${if (playing) "played" else "stopped"}: the counter's subtitle: $bad", bad == null)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} playing={1}")
        fun cases(): List<Array<Any>> = Lang.entries.flatMap { l -> listOf(arrayOf<Any>(l, true), arrayOf<Any>(l, false)) }

        /**
         * The smallest the subtitle is drawn at 200 %: a quarter bigger than at 100 % (labelSmall, 12 sp). Before tour 10 it
         * fitted its 76 dp by shrinking back to about its 100 % size (« Zatrzymany » 12 dp, « Durduruldu » 12.8 dp).
         */
        private const val READABLE = 15f
    }
}
