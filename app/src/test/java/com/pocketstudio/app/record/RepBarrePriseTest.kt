package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-BARRE-PRISE, on a phone of 360 x 780 dp whose font is at 200 %: « En très gros texte, quand je lance une prise,
 * les touches du clavier restent entières et jouables. » The take's bar (its count-in above all) grew to 267 dp and pushed
 * the bottom of the keys off the page.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepBarrePriseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private val px get() = compose.density.density

    private fun whole(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let {
        Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat()))
    }

    private fun seen(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The bar's take as the engine would have it: without it (these tests), a take never counts in. */
    @Suppress("UNCHECKED_CAST")
    private fun put(change: (NoteTakeUi) -> NoteTakeUi) {
        val flow = h.vm.javaClass.getDeclaredField("_noteTake").apply { isAccessible = true }.get(h.vm) as MutableStateFlow<NoteTakeUi?>
        flow.value = change(flow.value!!)
        compose.waitForIdle()
    }

    @Test
    fun inHugeTextTheKeysStayWholeFromTheCountInToMyFirstNote() {
        try {
            RuntimeEnvironment.setFontScale(2f)
            h.start(simple = true)
            compose.onNodeWithTag("tab_simple_Clavier").performClick()
            compose.waitForIdle()
            h.vm.playingForTest = true
            compose.onNodeWithTag("record_start").performClick()
            compose.waitForIdle()

            val wrong = ArrayList<String>()
            var first: Rect? = null
            fun look(moment: String) {
                val bar = whole("record_running")
                println("REP-BARRE-PRISE $moment: bar ${bar.height / px} dp, key ${whole("key_60").top / px}..${whole("key_60").bottom / px}, seen to ${seen("key_60").bottom / px}")
                for (tag in listOf("key_60", "key_64", "record_stop")) {
                    val w = whole(tag)
                    val s = seen(tag)
                    if (s.height < w.height - 1f || s.width < w.width - 1f) wrong += "$moment: $tag is cut, ${s.height / px} dp in view of ${w.height / px}"
                    if (w.bottom > whole("thumb_bar").top + 1f) wrong += "$moment: $tag goes under the thumb's bar"
                }
                val key = whole("key_60")
                // The least height of the keys in big letters (SynthScreen, Tour 8).
                if (key.height < 110f * px - 1f) wrong += "$moment: the keys are ${key.height / px} dp high"
                val start = first ?: key.also { first = it }
                if (start != key) wrong += "$moment: the keys move from ${start.top / px} to ${key.top / px} dp"
            }
            put { it.copy(phase = TakePhase.COUNT_IN, beatsLeft = 4) }
            look("count-in")
            put { it.copy(phase = TakePhase.RECORDING, beatsLeft = 0) }
            look("take")
            put { it.copy(notes = 1) }
            look("first note")
            put { it.copy(notes = 12, hits = 34) }
            look("notes and hits")
            assertEquals(emptyList<String>(), wrong)
        } finally {
            h.finish()
        }
    }

    /**
     * The bar alone, in every language, as wide as on that phone (336 dp) and on a wide one (387), at 200 %, and at 150 %,
     * from which its words go over its buttons: no word cut in two, no line lost, « ■ Arrêter » never moves, and the bar leaves the keys their room.
     */
    @Test
    fun inEveryLanguageTheTakesBarLeavesTheKeysTheirRoom() {
        var width by mutableStateOf(336)
        var font by mutableStateOf(2f)
        var lang by mutableStateOf(Lang.FR)
        var take by mutableStateOf<NoteTakeUi?>(null)
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, font),
                LocalLayoutDirection provides com.pocketstudio.ui.layoutDirectionOf(lang.rtl),
            ) {
                PocketStudioTheme {
                    // One size and one language at a time: each starts anew, as the phone's settings start the app anew.
                    key(width, font, lang) {
                        Column(Modifier.width(width.dp).testTag("bar_box")) {
                            RecordBar(RecordBarUi(take, tr("Enregistrer ma mélodie"), counter = { tr("%1\$s · mes. %2\$d/%3\$d", "Couplet", 12, 16) }), RecordBarActions())
                        }
                    }
                }
            }
        }
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for ((w, f) in listOf(336 to 2f, 387 to 2f, 336 to 1.5f)) {
            take = null
            I18n.lang = l
            lang = l
            width = w
            font = f
            compose.waitForIdle()
            var stop: Any? = null
            var tall = 0f
            for ((moment, t) in listOf(
                "count-in" to NoteTakeUi(TakeSource.KEYS, TakePhase.COUNT_IN, beatsLeft = 4),
                "take" to NoteTakeUi(TakeSource.KEYS, TakePhase.RECORDING),
                "first note" to NoteTakeUi(TakeSource.KEYS, TakePhase.RECORDING, notes = 1),
                "notes and hits" to NoteTakeUi(TakeSource.KEYS, TakePhase.RECORDING, notes = 12, hits = 34),
            )) {
                take = t
                compose.waitForIdle()
                val b = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot()
                val high = (b.bottom - b.top).value
                tall = maxOf(tall, high)
                val at = compose.onNodeWithTag("record_stop").getUnclippedBoundsInRoot()
                if (stop != null && stop != at) wrong += "$l $w dp × $f, $moment: « Arrêter » moves from $stop to $at"
                stop = at
                if (high > ROOM) wrong += "$l $w dp × $f, $moment: the bar is $high dp tall"
                for (n in compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()) {
                    val got = ArrayList<TextLayoutResult>()
                    n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(got)
                    val r = got.firstOrNull() ?: continue
                    val text = r.layoutInput.text.text
                    // Japanese, Korean and Chinese lines may end after any letter.
                    val anywhere = l == Lang.JA || l == Lang.KO || l == Lang.ZH_CN
                    if (!anywhere && com.pocketstudio.ui.splitsAWord(r, text)) wrong += "$l $w dp × $f, $moment: « $text » is cut inside a word"
                    if (r.lineCount > 0 && (r.isLineEllipsized(r.lineCount - 1) || r.getLineEnd(r.lineCount - 1) < text.length)) wrong += "$l $w dp × $f, $moment: « $text » is not whole"
                }
            }
            println("REP-BARRE-PRISE $l $w dp × $f: $tall dp")
        }
        assertTrue("${wrong.size}:\n${wrong.take(40).joinToString("\n")}", wrong.isEmpty())
    }

    private companion object {
        /** Above it, on that phone at 200 %, the keys at their least height (110 dp) no longer stand whole over the tabs. */
        const val ROOM = 234f
    }
}
