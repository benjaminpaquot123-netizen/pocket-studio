package com.pocketstudio.app.mixer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.guide.SheetTarget
import com.pocketstudio.app.guide.TrackSheet
import com.pocketstudio.app.guide.TrackSheetActions
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveFx
import com.pocketstudio.app.live.LiveFxState
import com.pocketstudio.app.live.LivePage
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.live.liveColumnsOf
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.rhythm.AloneButton
import com.pocketstudio.app.session.SongChordsStrip
import com.pocketstudio.model.Channel
import com.pocketstudio.model.SoundKind
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.guide.GuideSheet
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.SheetOften
import com.pocketstudio.model.guide.SheetSound
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.Neon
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
 * Tour 10, T10-COULEURS: green means « it plays » or « good level » only (mo2), a chosen chip or an action is
 * orange; at the phone's font 130 % the effects box keeps each text off its sliders (A4-L3) and each effect's name
 * on one line (T14); the bass's sheet shows « → n autres » past its last part box (MISC-22); the song's chords
 * show each part's whole name (mo1); the Live's DUB page gives each slider its height on a short panel (mo24).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h1300dp-xxhdpi")
class Tour10CouleursLookTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun nodes(): List<SemanticsNode> =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true).fetchSemanticsNodes()

    private fun tagOf(n: SemanticsNode) = n.config.getOrElse(SemanticsProperties.TestTag) { "" }

    /** The share of a node's pixels whose green clearly leads (the playing / good-level green). */
    private fun greenShare(tag: String): Float {
        val size = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().size
        check(size.width > 0 && size.height > 0) { "$tag has no size ($size)" }
        val img = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage()
        val px = IntArray(img.width * img.height)
        img.readPixels(px)
        val green = px.count { c ->
            val r = (c shr 16) and 0xff
            val g = (c shr 8) and 0xff
            val b = c and 0xff
            g > r + 40 && g > b + 40
        }
        return green.toFloat() / px.size
    }

    @Test
    fun noChosenChipNorActionIsGreen() {
        val inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.COMPRESSOR), Insert.of(EffectType.EQ)))
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().background(Neon.Background).padding(12.dp)) {
                    Box(Modifier.testTag("alone_box")) { AloneButton(true, "Écouter seule", "Basse", "alone_on") {} }
                    Box(Modifier.testTag("chain_box")) { InsertChain(0, inserts, MixerActions()) }
                    QuickFxPanel(0, Channel(), QuickFxActions())
                }
            }
        }
        compose.onNodeWithTag("fx_chip_0_1").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        val problems = ArrayList<String>()
        for (tag in listOf("alone_box", "fx_chip_0_1", "quick_fx_0")) {
            val share = greenShare(tag)
            if (share > 0.02f) problems += "$tag is ${"%.1f".format(share * 100)} % green"
        }
        shot("colours")
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private var opened = false
    private var lang by mutableStateOf(Lang.FR)

    @Test
    fun theLivesChosenTrackIsNotGreen() {
        val song = acidTechnoSong()
        val columns = liveColumnsOf(song)
        compose.setContent {
            PocketStudioTheme {
                val state = remember { LiveFxState().also { it.target = columns.first().channel } }
                Box(Modifier.fillMaxSize().background(Neon.Background)) { LiveFx(LiveScreenUi(song), columns, LiveActions(), Modifier, state) }
            }
        }
        compose.waitForIdle()
        val share = greenShare("live_fx_" + columns.first().key)
        shot("live_fx")
        assertTrue("the chosen track's chip is ${"%.1f".format(share * 100)} % green", share <= 0.02f)
    }

    /** With T10_SHOTS set, the whole screen saved there, to look at before and after. */
    private fun shot(name: String) {
        val dir = System.getenv("T10_SHOTS") ?: return
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        java.io.File(dir).mkdirs()
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun openChain(lang: Lang) {
        RuntimeEnvironment.setFontScale(1.3f)
        I18n.lang = lang
        this.lang = lang
        val inserts = Mixer.sanitizeInserts(listOf(
            Insert.of(EffectType.COMPRESSOR), Insert.of(EffectType.EQ), Insert.of(EffectType.CHORUS), Insert.of(EffectType.PARAM_EQ),
        ))
        if (!opened) compose.setContent {
            I18n.lang = this.lang
            key(this.lang) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize().background(Neon.Background).padding(12.dp).testTag("box")) {
                        InsertChain(0, inserts, MixerActions())
                    }
                }
            }
        }
        opened = true
        compose.waitForIdle()
        compose.onNodeWithTag("fx_chip_0_1").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    @Test
    fun noTextOverASliderAtFont130() {
        RuntimeEnvironment.setFontScale(1.3f)
        val channel = Channel(
            inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION), Insert.of(EffectType.ECHO).copy(bypass = true), Insert.of(EffectType.OTT))),
            sends = listOf(0.2f, 0f),
        )
        val actions = MixerActions(kindOf = { SoundKind.LEAD })
        compose.setContent {
            I18n.lang = this.lang
            key(this.lang) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize().background(Neon.Background).verticalScroll(rememberScrollState()).padding(12.dp)) { EffectsBox(2, channel, actions) }
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.NL)) {
            I18n.lang = l
            lang = l
            compose.waitForIdle()
            compose.onNodeWithTag("fx_chip_2_0").performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
            problems += textsOverSliders().map { "$l $it" }
            shot("effects_box_$l")
        }
        assertTrue(problems.distinct().joinToString("\n"), problems.isEmpty())
    }

    /** The texts drawn over a slider, its own value read inside it apart. */
    private fun textsOverSliders(): List<String> {
        val all = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        val sliders = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo), useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.boundsInRoot }
        assertTrue("sliders shown", sliders.isNotEmpty())
        val problems = ArrayList<String>()
        for (t in all) {
            val r: Rect = t.boundsInRoot
            if (r.width <= 0f || r.height <= 0f) continue
            for (s in sliders) {
                val w = minOf(r.right, s.right) - maxOf(r.left, s.left)
                val h = minOf(r.bottom, s.bottom) - maxOf(r.top, s.top)
                if (w > 1f && h > 1f && !(s.contains(r.topLeft) && s.contains(r.bottomRight.copy(x = r.right - 0.5f, y = r.bottom - 0.5f))))
                    problems += "« ${t.config[SemanticsProperties.Text].joinToString()} » $r over a slider $s"
            }
        }
        return problems
    }

    @Test
    fun eachEffectsNameOnOneLine() {
        val problems = ArrayList<String>()
        for (lang in listOf(Lang.FR, Lang.DE)) {
            openChain(lang)
            for (n in nodes().filter { tagOf(it).startsWith("fx_chip_0_") }) {
                val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
                    .filter { t -> n.boundsInRoot.contains(t.boundsInRoot.center) }
                for (t in texts) {
                    val layouts = ArrayList<TextLayoutResult>()
                    if (SemanticsActions.GetTextLayoutResult in t.config) t.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
                    val lines = layouts.firstOrNull()?.lineCount ?: 1
                    if (lines > 1) problems += "${lang.code} ${tagOf(n)}: « ${t.config[SemanticsProperties.Text].joinToString()} » on $lines lines"
                }
            }
        }
        shot("fx_names")
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun theBassSheetShowsTheMorePastItsParts() {
        val sheet = GuideSheet(
            GuideTrack("inst:1", "bass", "Basse", 1), SheetSound("Basse"), emptyList(), List(20) { it % 2 == 0 }, null,
            emptyList(), listOf(0f, 0f), SheetOften(null, false, emptyList()), emptyList(), emptyList(), emptyList(), emptyList(),
        )
        compose.setContent {
            PocketStudioTheme {
                TrackSheet("Basse", sheet, List(20) { "Partie ${it + 1}" }, listOf(SheetTarget("inst:1", "Basse")), null, TrackSheetActions())
            }
        }
        compose.waitForIdle()
        shot("bass_sheet")
        assertTrue("« → n autres » under the part boxes", nodes().any { tagOf(it) == "track_sheet_parts_more" })
    }

    @Test
    fun eachPartsWholeNameInTheSongChordsAtFont130() {
        RuntimeEnvironment.setFontScale(1.3f)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().padding(12.dp).testTag("song_chords")) {
                    SongChordsStrip(listOf(
                        "Refrain final avec la grande montée" to listOf("Am", "F", "C", "G", "Am", "F", "C", "G"),
                        "Couplet" to listOf("Dm", "G"),
                    )) {}
                }
            }
        }
        compose.waitForIdle()
        val names = setOf("Refrain final avec la grande montée", "Couplet")
        for (n in names) compose.onNodeWithText(n, substring = true, useUnmergedTree = true).assertExists()
        val cuts = CutWords.under(compose, "song_chords").filter { it.text in names }
        shot("song_chords")
        assertTrue(cuts.joinToString("\n"), cuts.isEmpty())
    }

    @Test
    fun theDubPageGivesEachSliderItsHeightOnAShortPanel() {
        val song = acidTechnoSong()
        compose.setContent {
            PocketStudioTheme {
                val state = remember { LiveFxState().also { it.page = LivePage.DUB } }
                Box(Modifier.fillMaxWidth().height(260.dp)) { LiveFx(LiveScreenUi(song), liveColumnsOf(song), LiveActions(), Modifier, state) }
            }
        }
        compose.waitForIdle()
        val problems = ArrayList<String>()
        for (tag in listOf("live_return_0", "live_return_1")) {
            // Reached by scrolling the page: the slider then shows whole, not cut by the panel's edge.
            runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo() }.onFailure { problems += "$tag: no scroll reaches it" }
            compose.waitForIdle()
            val n = nodes().firstOrNull { tagOf(it) == tag }
            if (n == null) { problems += "$tag missing"; continue }
            val h = n.boundsInRoot.height / 3f
            if (h < 27f) problems += "$tag shows $h dp of its 28 dp thumb"
        }
        shot("live_dub")
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
