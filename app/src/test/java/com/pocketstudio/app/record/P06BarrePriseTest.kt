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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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
import kotlin.math.abs

/** Lot P-06, the record bar: from « ● Enregistrer » to the take's card, its height, its words and what TalkBack hears. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06BarrePriseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var width by mutableStateOf(336)
    private var font by mutableStateOf(1f)
    private var compact by mutableStateOf(false)
    private var lang by mutableStateOf(Lang.FR)
    private var page by mutableStateOf(0)
    private var alive = false
    private var take by mutableStateOf<NoteTakeUi?>(null)
    private var counter by mutableStateOf<String?>(null)
    private val wrong = ArrayList<String>()

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private fun bar() = compose.setContent {
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, font),
            LocalLayoutDirection provides com.pocketstudio.ui.layoutDirectionOf(lang.rtl),
        ) {
            PocketStudioTheme {
                // [alive]: the same bar all along, as the page keeps it when the phone's letters change.
                key(if (alive) page else listOf(width, font, compact, lang)) {
                    Column(Modifier.width(width.dp).testTag("bar_box")) {
                        RecordBar(RecordBarUi(take, tr("Enregistrer ma mélodie"), counter = { counter }), RecordBarActions(), compact = compact)
                    }
                }
            }
        }
    }

    private fun idle(w: Int, f: Float, low: Boolean = false, l: Lang = Lang.FR) {
        take = null
        counter = null
        I18n.lang = l
        lang = l
        width = w
        font = f
        compact = low
        compose.waitForIdle()
    }

    private fun show(phase: TakePhase, notes: Int = 0) {
        take = NoteTakeUi(TakeSource.KEYS, phase, beatsLeft = if (phase == TakePhase.COUNT_IN) 4 else 0, notes = notes)
        compose.waitForIdle()
    }

    private fun high() = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { (it.bottom - it.top).value }

    private fun nodes(root: String): List<SemanticsNode> {
        val all = ArrayList<SemanticsNode>()
        fun walk(n: SemanticsNode) { all += n; n.children.forEach(::walk) }
        walk(compose.onNodeWithTag(root, useUnmergedTree = true).fetchSemanticsNode())
        return all
    }

    private fun words(root: String): List<TextLayoutResult> = nodes(root).mapNotNull { n ->
        val got = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(got)
        got.firstOrNull()
    }

    /** Not [TextLayoutResult.hasVisualOverflow]: read from the semantics it compares a short word with the whole room it was offered. */
    private fun tooBig(r: TextLayoutResult) = r.multiParagraph.didExceedMaxLines || r.multiParagraph.height > r.size.height + 1f ||
        (0 until r.lineCount).any { r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1f }

    /** Every word of [root] whole: none cut in two, none lost, none in « … ». */
    private fun whole(root: String, where: String) = words(root).forEach { r ->
        val text = r.layoutInput.text.text
        if (com.pocketstudio.ui.splitsAWord(r, text)) wrong += "$where: « $text » is cut inside a word"
        if (tooBig(r) || (r.lineCount > 0 && (r.isLineEllipsized(r.lineCount - 1) || r.getLineEnd(r.lineCount - 1) < text.length))) wrong += "$where: « $text » is not whole"
    }

    /** « Enregistrement » on one line, and nothing of the take cut. */
    private fun titleWhole(where: String) {
        val title = words("record_running").filter { it.layoutInput.text.text == tr("Enregistrement") }
        if (title.size != 1) wrong += "$where: « ${tr("Enregistrement")} » is shown ${title.size} times"
        else if (title[0].lineCount != 1) wrong += "$where: the title takes ${title[0].lineCount} lines"
        whole("record_running", where)
    }

    private fun verdict() = assertTrue("${wrong.size}:\n${wrong.take(40).joinToString("\n")}", wrong.isEmpty())

    /** S-t17mix-1, « Je touche « Enregistrer » : les touches et les pas ne descendent pas. » (it grew by 12 to 35 dp). */
    @Test
    fun theBarKeepsItsHeightFromTheButtonToTheTake() {
        bar()
        for (l in Lang.entries) for (low in listOf(false, true)) for (w in if (l == Lang.FR) listOf(253, 312, 336, 363, 387) else listOf(253, 336)) for (f in if (l == Lang.FR) listOf(1f, 1.15f, 1.3f, 1.5f, 2f) else listOf(1f, 1.3f, 2f)) {
            idle(w, f, low, l)
            val before = high()
            counter = "Couplet · mes. 12/16"
            show(TakePhase.COUNT_IN)
            val counting = high()
            show(TakePhase.RECORDING)
            val taking = high()
            show(TakePhase.RECORDING, notes = 12)
            val played = high()
            if (listOf(counting, taking, played).any { abs(it - before) > 0.6f }) wrong += "$l $w dp × $f${if (low) ", low" else ""}: $before dp, then $counting, $taking and $played"
        }
        verdict()
    }

    /** S-t17mix-1 again: a page opened during a take has the height its button will have, at every size and in every language. */
    @Test
    fun aPageOpenedDuringATakeHasTheButtonsHeight() {
        alive = true
        bar()
        for (l in Lang.entries) for (low in listOf(false, true)) for (w in listOf(253, 336)) for (f in listOf(1f, 1.3f, 2f)) {
            idle(w, f, low, l)
            show(TakePhase.RECORDING, notes = 3)
            page++
            compose.waitForIdle()
            compose.onNodeWithTag("record_running").fetchSemanticsNode()
            val taking = high()
            take = null
            compose.waitForIdle()
            if (abs(high() - taking) > 0.6f) wrong += "$l $w dp × $f${if (low) ", low" else ""}: $taking dp in the take, ${high()} after"
        }
        verdict()
    }

    /** S-t17mix-1 again: letters made bigger during the take, the bar takes the height the button has with them. */
    @Test
    fun biggerLettersDuringATakeGiveTheButtonsNewHeight() {
        alive = true
        bar()
        for (w in listOf(253, 336)) for (from in listOf(1f, 1.3f, 2f)) for (to in listOf(1f, 1.3f, 2f)) {
            idle(w, from)
            show(TakePhase.RECORDING, notes = 3)
            font = to
            compose.waitForIdle()
            val taking = high()
            take = null
            compose.waitForIdle()
            if (abs(high() - taking) > 0.6f) wrong += "$w dp, × $from then × $to: $taking dp in the take, ${high()} after"
        }
        verdict()
    }

    /** V2-240, « Pendant la prise, je lis « Enregistrement » d'un seul tenant. » */
    @Test
    fun theTakesTitleReadsInOnePiece() {
        bar()
        for (l in Lang.entries) for (c in listOf(null, "Couplet · mes. 12/16")) for (w in if (l == Lang.FR) listOf(312, 336, 363, 387) else listOf(312, 336)) for (f in if (l == Lang.FR) listOf(1f, 1.15f, 1.3f, 1.5f, 2f) else listOf(1f, 1.3f, 2f)) {
            idle(w, f, l = l)
            counter = c
            show(TakePhase.RECORDING)
            titleWhole("$l $w dp × $f, counter $c")
            show(TakePhase.RECORDING, notes = 12)
            titleWhole("$l $w dp × $f, counter $c, 12 notes")
        }
        verdict()
    }

    /** R-35-130, « À 130 % de police et 130 % d'interface, je lis « Enregistrement » en entier pendant la prise. » (360 / 1.3 - 24 = 253 dp.) */
    @Test
    fun theTakesTitleReadsWholeAt130And130() {
        bar()
        for (l in Lang.entries) for (c in listOf(null, "Couplet · mes. 12/16")) {
            idle(253, 1.3f, l = l)
            counter = c
            show(TakePhase.RECORDING, notes = 12)
            titleWhole("$l 253 dp × 1.3, counter $c")
        }
        verdict()
    }

    /** S-barreprise-1, « Écran très étroit (253 dp) : aucun mot de la barre de prise n'est coupé (« Enregistre/ment »). » */
    @Test
    fun onAVeryNarrowScreenNoWordIsCut() {
        bar()
        for (l in Lang.entries) for (c in listOf(null, "Couplet · mes. 12/16")) {
            idle(253, 1f, l = l)
            counter = c
            show(TakePhase.COUNT_IN)
            whole("record_running", "$l count-in, counter $c")
            show(TakePhase.RECORDING)
            titleWhole("$l take, counter $c")
            show(TakePhase.RECORDING, notes = 12)
            titleWhole("$l 12 notes, counter $c")
        }
        verdict()
    }

    /** S-barreprise-2, « Texte à 150 % et nom de partie très long : la barre de prise ne grandit pas après le décompte. » */
    @Test
    fun aVeryLongPartNameDoesNotGrowTheBar() {
        bar()
        for (w in listOf(253, 336, 387)) for (f in listOf(1f, 1.3f, 1.5f, 2f)) {
            idle(w, f)
            counter = "Intro · mes. 1/4"
            show(TakePhase.COUNT_IN)
            val counting = high()
            counter = "Refrain final avec toutes les voix du quartier et la sirène · mes. 12/16"
            show(TakePhase.RECORDING)
            if (abs(high() - counting) > 0.6f) wrong += "$w dp × $f: $counting dp in the count-in, ${high()} in the take"
            whole("record_running", "$w dp × $f")
            // What the bar does not show of it, TalkBack says.
            val said = nodes("record_running").flatMap { it.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }
            if (said.none { counter!! in it }) wrong += "$w dp × $f: the counter is said nowhere whole ($said)"
        }
        verdict()
    }

    /** S-barreprise-3, « Au décompte, TalkBack lit « Prêt ? » avant « La prise commence après le décompte. ». » */
    @Test
    fun talkBackSaysReadyBeforeTheSentence() {
        bar()
        for (l in listOf(Lang.FR, Lang.EN, Lang.AR)) for (w in listOf(253, 336, 387)) for (f in listOf(1f, 1.15f, 1.3f, 1.5f, 2f)) {
            idle(w, f, l = l)
            show(TakePhase.COUNT_IN)
            val said = nodes("record_running").joinToString(" | ") { n ->
                n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
            }
            val ready = said.indexOf(tr("Prêt ?"))
            val sentence = said.indexOf(tr("La prise commence après le décompte."))
            if (ready < 0 || sentence < 0 || ready > sentence) wrong += "$l $w dp × $f: « $said »"
        }
        verdict()
    }

    /** The chief's point: at 200 % of text and 130 % of interface, « Garder », « Refaire » and « Remettre en rythme » read whole and are touched. */
    @Test
    fun theThreeWaysOnReadWholeInHugeText() {
        bar()
        for (source in listOf(TakeSource.KEYS, TakeSource.CAPTURE)) for (strength in listOf(null, 1f)) for (w in listOf(253, 336, 387)) for (f in listOf(1f, 1.3f, 1.5f, 2f)) {
            idle(w, f)
            take = NoteTakeUi(source, TakePhase.DONE, notes = 12, strength = strength)
            compose.waitForIdle()
            val where = "$source $w dp × $f, strength $strength"
            for (tag in listOf("take_keep", "take_in_time", "take_redo")) {
                whole(tag, where)
                val b = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
                if ((b.bottom - b.top).value < 47.9f || (b.right - b.left).value < 47.9f) wrong += "$where: $tag is $b"
            }
        }
        verdict()
    }

    /** S-10-1, « Texte à 200 % sur un téléphone de 360 dp, je lance une prise : la barre ne grandit pas d'un coup et je peux jouer toutes les touches. » */
    @Test
    fun inHugeTextTheTakeStartsWithoutMovingTheKeys() {
        val h = AppHarness(compose)
        try {
            RuntimeEnvironment.setFontScale(2f)
            h.start(simple = true)
            compose.onNodeWithTag("tab_simple_Clavier").performClick()
            compose.waitForIdle()
            val px = compose.density.density
            fun rect(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let { Rect(it.positionInRoot, Size(it.size.width.toFloat(), it.size.height.toFloat())) }
            fun seen(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val before = rect("key_60")
            h.vm.playingForTest = true
            compose.onNodeWithTag("record_start").performClick()
            compose.waitForIdle()
            @Suppress("UNCHECKED_CAST")
            val flow = h.vm.javaClass.getDeclaredField("_noteTake").apply { isAccessible = true }.get(h.vm) as MutableStateFlow<NoteTakeUi?>
            val started = flow.value!!
            for (t in listOf(started.copy(phase = TakePhase.COUNT_IN, beatsLeft = 4), started.copy(phase = TakePhase.RECORDING, beatsLeft = 0), started.copy(phase = TakePhase.RECORDING, notes = 1))) {
                flow.value = t
                compose.waitForIdle()
                val where = "${t.phase}, ${t.notes} notes"
                if (abs(rect("key_60").top - before.top) > px) wrong += "$where: the keys go from ${before.top / px} to ${rect("key_60").top / px} dp"
                for (tag in listOf("key_60", "key_62", "key_64")) {
                    if (seen(tag).height < rect(tag).height - 1f) wrong += "$where: $tag shows ${seen(tag).height / px} dp of ${rect(tag).height / px}"
                    if (rect(tag).bottom > rect("thumb_bar").top + 1f) wrong += "$where: $tag goes under the thumb's bar"
                }
            }
            assertEquals(emptyList<String>(), wrong)
        } finally {
            h.finish()
        }
    }
}
