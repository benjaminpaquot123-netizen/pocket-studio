package com.pocketstudio.app.padlive

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsCard
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot REP-T17-PADLIVE: what Pad Live says of its two red buttons, a pad cleared, a pack's takes, its pages and packs. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepT17PadliveWordsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private val starter: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )
    private val packed: LivePads = PadLive.placed(LivePads(), 0, List(16) { LiveClip("t$it.wav", "Techno $it", 4) })

    private fun ui(pads: LivePads = starter, pack: String = "fete", canUndo: Boolean = false, tempo: Double = 100.0) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = pack, playing = false, tempoBpm = tempo, beatsPerBar = 4, canUndo = canUndo,
    )

    private var shown by mutableStateOf(ui())

    private fun show(actions: PadLiveActions = PadLiveActions()) = compose.setContent {
        PocketStudioTheme { PadLiveScreen(shown, actions, clockOf = { -1 }, still = true) }
    }

    @After
    fun end() {
        I18n.lang = Lang.FR
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    private fun node(tag: String): SemanticsNode? = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().firstOrNull()

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (n.config.getOrNull(SemanticsProperties.Text) != null) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }

    private fun words(n: SemanticsNode): String = texts(n).joinToString(" ") { t -> t.config[SemanticsProperties.Text].joinToString("") { it.text } }

    /** The text of [n] is cut, ellipsized or breaks inside a word. */
    private fun cut(n: SemanticsNode): Boolean {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        if (r.lineCount > 1) return !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(0)
    }

    /** T17-55: before any touch, what REC keeps and what the other red button keeps, and where, whole, in every language. */
    private fun bothTakesAreSaid(lying: Boolean = false) {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) { PocketStudioTheme { PadLiveScreen(ui(), PadLiveActions(), clockOf = { -1 }, still = true) } }
        }
        compose.waitForIdle()
        val said = node("padlive_two_takes")
        assertNotNull("a line says both takes", said)
        val words = words(said!!)
        for (w in listOf("REC", "Morceau", "pad", "brique")) assertTrue("« $w » is said: $words", w in words)
        val screen = node("padlive")!!.boundsInRoot
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            if (lying) compose.onNodeWithTag("padlive_two_takes", useUnmergedTree = true).performScrollTo()
            compose.waitForIdle()
            val n = node("padlive_two_takes")!!
            val b = n.boundsInRoot
            if (!n.layoutInfo.isPlaced) problems += "${l.code}: not shown"
            if (texts(n).any { cut(it) }) problems += "${l.code}: ${words(n)}"
            if (b.bottom > screen.bottom || b.height < n.size.height - 1) problems += "${l.code}: off the screen"
            if (b.bottom > node("padlive_played")!!.boundsInRoot.top + 1) problems += "${l.code}: over the button"
        }
        assertTrue("cut: $problems", problems.isEmpty())
    }

    /** T17-55: lying down, the line of both takes comes under the effects, a scroll away, and pushes none of them out of sight. */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xhdpi")
    fun lyingDownTheLineLeavesTheEffectsWhole() {
        show()
        compose.waitForIdle()
        val line = compose.onNodeWithTag("padlive_two_takes", useUnmergedTree = true).fetchSemanticsNode()
        val effects = listOf("filter", "echo", "roll").map { compose.onNodeWithTag("padlive_fx_$it", useUnmergedTree = true).fetchSemanticsNode() }
        for (e in effects) {
            assertTrue("an effect is whole: ${e.boundsInRoot} of ${e.size}", e.boundsInRoot.height >= e.size.height - 1)
            assertTrue("the line is under the effects", line.positionInRoot.y >= e.positionInRoot.y + e.size.height)
        }
        compose.onNodeWithTag("padlive_two_takes", useUnmergedTree = true).performScrollTo()
        compose.waitForIdle()
        val b = node("padlive_two_takes")!!
        assertTrue("a scroll shows it whole", b.boundsInRoot.height >= b.size.height - 1)
    }

    @Test
    fun bothTakesAreSaidOnASmallPhone() = bothTakesAreSaid()

    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun bothTakesAreSaidOnATallPhone() = bothTakesAreSaid()

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun bothTakesAreSaidLyingDown() = bothTakesAreSaid(lying = true)

    /** T17-55: « Partager ma perf » with no perf: the take of the other button is on its pad or in its brick. */
    @Test
    fun noPerfSaysWhereTheOtherTakeIs() {
        compose.setContent {
            PocketStudioTheme { PerfShareContent(PerfShareUi(0, 0, ExportFormat.entries.first(), PerfStemsUi.Idle, false), PerfShareActions()) }
        }
        val words = words(node("perf_share_none")!!)
        assertTrue(words, words.startsWith("Pas encore de perf gardée"))
        assertTrue(words, "Enregistrer ce que je joue" in words && "pad" in words && "brique" in words)
    }

    /** T17-45: « Vider » in a pad's settings: « Annuler » shows under the pads and gives the pad back; it leaves after 12 s. */
    @Test
    fun aClearedPadShowsItsUndo() {
        var undone = 0
        show(PadLiveActions(
            clear = { pad -> shown = ui(starter.withAt(pad, null), canUndo = true) },
            undo = { undone++; shown = ui() },
        ))
        fun clear() {
            compose.onNodeWithTag("padlive_mode_0").performClick()
            compose.onNodeWithTag("padlive_clear").performScrollTo().performClick()
            compose.waitForIdle()
        }
        clear()
        val offer = node("padlive_clear_offer")
        assertNotNull("the undo shows without « Plus »", offer)
        assertTrue(words(offer!!), "A1" in words(offer) && "Annuler" in words(offer))
        compose.onNodeWithTag("padlive_clear_undo").performClick()
        compose.waitForIdle()
        assertEquals(1, undone)
        assertNull("undone: the line leaves", node("padlive_clear_offer"))
        clear()
        assertNotNull(node("padlive_clear_offer"))
        compose.mainClock.advanceTimeBy(PACK_UNDO_MS + 500)
        compose.waitForIdle()
        assertNull("it leaves by itself", node("padlive_clear_offer"))
        // Another change after « Vider »: « Annuler » would undo that change, it leaves.
        shown = ui()
        compose.waitForIdle()
        clear()
        shown = ui(starter.withAt(0, null).withAt(1, null), canUndo = true)
        compose.waitForIdle()
        assertNull("another change ends it", node("padlive_clear_offer"))
    }

    /** T17-45: Morceau's « Pads live » has no « Annuler » beside it: « Vider » asks a second touch. */
    @Test
    fun theCardsClearAsksASecondTouch() {
        val cleared = ArrayList<Int>()
        compose.setContent {
            PocketStudioTheme { LivePadsCard(LivePadsUi(LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8)), List(8) { 0 }, editing = 0), LivePadsActions(clear = { cleared += it })) }
        }
        val clear = SemanticsMatcher("the clear button") { n ->
            n.config.getOrNull(SemanticsActions.OnClick) != null && n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Vider" in it.text }
        }
        compose.onNode(clear).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue("one touch clears nothing: $cleared", cleared.isEmpty())
        compose.onNode(clear).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertEquals(listOf(0), cleared)
    }

    private fun packOver(before: LivePads): String {
        shown = ui(before)
        show()
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(packed, canUndo = true)
        compose.waitForIdle()
        return words(node("padlive_pack_offer")!!)
    }

    /** T17-46: a pack that takes my take's place says so. */
    @Test
    fun aPackThatTakesMyTakeAwaySaysIt() {
        val said = packOver(starter.withAt(3, LiveClip("p.wav", "Ma prise 1", 8)))
        assertTrue(said, "Ma prise 1" in said && "Annuler" in said)
    }

    /** T17-46: a take on another page stays: nothing said of it. */
    @Test
    fun aTakeThatStaysIsNotSaid() {
        val take = LiveClip("p.wav", "Ma prise 1", 8)
        shown = ui(starter.withAt(PadLive.PAGE_SIZE, take))
        show()
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(packed.withAt(PadLive.PAGE_SIZE, take), canUndo = true)
        compose.waitForIdle()
        val said = words(node("padlive_pack_offer")!!)
        assertTrue(said, "Ma prise" !in said)
    }

    /** T17-87: a page that plays its pack as soon as it is touched is not said « vide »; a page that stays silent is. */
    private fun pageB(set: PadLiveSet): String {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "t17plw-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Live", live = starter, padLive = set).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {}, fete = { emptyMap() }, welcome = false, welcomed = {})
            }
        }
        compose.waitForIdle()
        return node("padlive_page_B")!!.config[SemanticsProperties.ContentDescription].joinToString()
    }

    @Test
    fun aPageWithItsPackInReserveIsNotEmpty() {
        val said = pageB(PadLiveSet(home = true))
        assertTrue(said, "vide" !in said)
    }

    @Test
    fun aPageThatStaysSilentIsEmpty() {
        val said = pageB(PadLiveSet())
        assertTrue(said, "vide" in said)
    }

    /** T17-84: every pack's name is whole in every language, text at 100 %. */
    private fun packNamesAreWhole() {
        var now by mutableStateOf(Lang.FR to PadLive.PACKS.first().id)
        compose.setContent {
            I18n.lang = now.first
            androidx.compose.runtime.key(now) {
                PocketStudioTheme { PadLiveScreen(ui(pack = now.second), PadLiveActions(), clockOf = { -1 }, still = true) }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) for (pack in PadLive.PACKS) {
            now = l to pack.id
            compose.waitForIdle()
            val name = texts(node("padlive_pack")!!)
            if (name.isEmpty() || name.any { cut(it) }) problems += "${l.code} ${pack.id}"
        }
        assertTrue("pack names cut: $problems", problems.isEmpty())
    }

    @Test
    fun packNamesAreWholeAt360() = packNamesAreWhole()

    @Test
    @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun packNamesAreWholeAt393() = packNamesAreWhole()

    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun packNamesAreWholeAt411() = packNamesAreWhole()

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun packNamesAreWholeLyingDown() = packNamesAreWhole()

    /** A phone standing up ([width] × [height] dp left to the app) at a large text, and the pads whose name had its room there. */
    private data class Big(val lang: Lang, val text: Float, val width: Int, val height: Int, val whole: List<Int>)

    private val bigTexts = listOf(
        Big(Lang.FR, 1.3f, 360, 660, listOf(0, 2, 3, 7, 11)),
        Big(Lang.EN, 1.3f, 360, 660, listOf(2, 7, 11)),
        Big(Lang.NL, 1.3f, 360, 708, listOf(2, 7, 11)),
        Big(Lang.ES, 1.3f, 360, 708, listOf(0, 2, 3, 7, 11)),
        Big(Lang.PT_BR, 1.3f, 360, 660, listOf(0, 2, 3, 7, 11)),
        Big(Lang.DE, 1.3f, 360, 708, listOf(2, 7, 11)),
        Big(Lang.IT, 1.3f, 360, 660, listOf(0, 2, 3, 7, 11)),
        Big(Lang.PL, 1.3f, 360, 648, listOf(2, 7, 11)),
        Big(Lang.TR, 1.3f, 360, 660, listOf(0, 2, 3, 7)),
        Big(Lang.ID, 1.3f, 360, 660, listOf(2, 7, 11)),
        Big(Lang.AR, 1.3f, 360, 684, listOf(2, 7, 11)),
        Big(Lang.JA, 1.3f, 360, 720, listOf(0, 2, 3, 7, 11, 12)),
        Big(Lang.KO, 1.3f, 360, 720, listOf(2, 7)),
        Big(Lang.ZH_CN, 1.3f, 360, 720, listOf(2, 7)),
        Big(Lang.FR, 1.5f, 360, 696, listOf(0, 2, 3, 7, 11)),
        Big(Lang.NL, 1.5f, 360, 744, listOf(2, 7, 11)),
        Big(Lang.PT_BR, 1.5f, 360, 684, listOf(0, 2, 3, 7, 11)),
        Big(Lang.PL, 1.5f, 360, 684, listOf(2, 7, 11)),
        Big(Lang.AR, 1.5f, 360, 768, listOf(2, 7, 11)),
        Big(Lang.FR, 2.0f, 360, 792, listOf(0, 2, 3, 7, 11)),
        Big(Lang.NL, 2.0f, 360, 840, listOf(2, 7, 11)),
        Big(Lang.ES, 2.0f, 411, 816, listOf(2, 7)),
        Big(Lang.PT_BR, 2.0f, 360, 816, listOf(0, 2, 3, 7, 11)),
        Big(Lang.PL, 2.0f, 360, 840, listOf(2, 7, 11)),
        Big(Lang.AR, 2.0f, 411, 864, listOf(7)),
    )

    /** Pad Live on each of [phones], one after the other: [look] at it. */
    private fun onEach(phones: List<Big>, look: (Big) -> Unit) {
        var now by mutableStateOf(phones.first())
        compose.setContent {
            I18n.lang = now.lang
            androidx.compose.runtime.key(now) {
                val density = androidx.compose.ui.platform.LocalDensity.current.density
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density, now.text),
                ) {
                    PocketStudioTheme {
                        Box(Modifier.requiredSize(now.width.dp, now.height.dp)) { PadLiveScreen(ui(), PadLiveActions(), clockOf = { -1 }, still = true) }
                    }
                }
            }
        }
        for (b in phones) {
            now = b
            compose.waitForIdle()
            look(b)
        }
    }

    /**
     * Lot REP-T17-PADLIVE-2: the room kept for the corner's word never cuts a name that is whole without it (« Bucle de … »
     * twice, the kick and the bass alike). The capture matrix lets Pad Live's « … » pass: only this test sees them.
     */
    @Test
    @Config(qualifiers = "w480dp-h1040dp-port-hdpi")
    fun aLargeTextLeavesTheNamesWhole() = namesAreWhole(bigTexts)

    /** The same on a denser screen (2.625, a real phone's): one pixel of rounding cut the names again. */
    @Test
    @Config(qualifiers = "w480dp-h1040dp-port-420dpi")
    fun aLargeTextLeavesTheNamesWholeOnADenserScreen() = namesAreWhole(
        listOf(
            Big(Lang.FR, 1.3f, 360, 657, listOf(0, 2, 3, 7, 11)),
            Big(Lang.FR, 1.3f, 411, 657, listOf(0, 2, 3, 7, 11)),
            Big(Lang.NL, 1.3f, 360, 706, listOf(2, 7, 11)),
            Big(Lang.NL, 1.3f, 411, 706, listOf(2, 7)),
            Big(Lang.ES, 1.3f, 360, 706, listOf(0, 2, 3, 7, 11)),
            Big(Lang.ES, 1.3f, 411, 706, listOf(2, 7)),
            Big(Lang.DE, 1.3f, 360, 706, listOf(2, 7, 11)),
            Big(Lang.DE, 1.3f, 411, 706, listOf(7)),
            Big(Lang.JA, 1.3f, 360, 720, listOf(0, 3, 7, 11, 12)),
            Big(Lang.JA, 1.3f, 411, 720, listOf(0, 2, 3, 7, 11)),
            Big(Lang.KO, 1.3f, 360, 720, listOf(2, 7)),
            Big(Lang.ZH_CN, 1.3f, 360, 720, listOf(7)),
            Big(Lang.ZH_CN, 1.3f, 411, 720, listOf(7)),
            Big(Lang.ID, 1.5f, 360, 811, listOf(7)),
        ),
    )

    private fun namesAreWhole(phones: List<Big>) {
        val problems = ArrayList<String>()
        onEach(phones) { b ->
            for (pad in b.whole) {
                val name = node("padlive_name_$pad")!!
                if (cut(name)) problems += "${b.lang.code} ${b.text} ${b.width}x${b.height}: ${words(name)}"
            }
        }
        assertTrue("names cut: $problems", problems.isEmpty())
    }

    /** Lot REP-T17-PADLIVE-2: pads a little lower for the line of both takes, their names stay under the corner's word (Arabic at 150 %). */
    @Test
    @Config(qualifiers = "w480dp-h1040dp-port-hdpi")
    fun aLargeTextKeepsTheNamesUnderTheCornersWord() {
        val problems = ArrayList<String>()
        onEach(listOf(Big(Lang.AR, 1.5f, 411, 888, listOf(2, 7)), Big(Lang.AR, 1.5f, 411, 900, listOf(2, 7)))) { b ->
            for (pad in b.whole) {
                val name = node("padlive_name_$pad")!!.boundsInRoot
                val word = node("padlive_word_$pad")!!.boundsInRoot
                if (name.top < word.bottom - 1.5f) problems += "${b.height} pad $pad: $name over $word"
            }
        }
        assertTrue("names over the corner's word: $problems", problems.isEmpty())
    }
}
