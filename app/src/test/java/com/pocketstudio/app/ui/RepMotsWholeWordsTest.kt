package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.remix.BOARD_RATE
import com.pocketstudio.app.remix.CutModel
import com.pocketstudio.app.remix.CutScreen
import com.pocketstudio.app.remix.NoStemBoardActions
import com.pocketstudio.app.remix.StemBoardActions
import com.pocketstudio.app.remix.StemBoardState
import com.pocketstudio.app.remix.StemBoardUi
import com.pocketstudio.app.remix.StemPeakSource
import com.pocketstudio.app.remix.StemPeaks
import com.pocketstudio.app.remix.VOCALS_STEM
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.app.synth.TrackAddChoices
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import com.pocketstudio.ui.splitsAWord
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** Short labels (« かんたん », « 第 2 小节 ») broken inside a word: [CutWords] lets a Chinese or Japanese text break anywhere. */
internal fun splitLabels(compose: ComposeContentTestRule, root: String, longest: Int = 12): List<String> =
    compose.onAllNodes(hasAnyAncestor(hasTestTag(root)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().mapNotNull { n ->
            val results = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            val layout = results.firstOrNull() ?: return@mapNotNull null
            val text = layout.layoutInput.text.text
            if (text.length <= longest && splitsAWord(layout, text)) "split: « $text » ${CutWords.tags(n)}" else null
        }

/** T12-27: at 130 % (the phone's font, or Réglages › Taille) no word is cut in two on the Live, the Découpe, Rythme and « + Piste ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepMotsWholeWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        I18n.everyday = false
        RuntimeEnvironment.setFontScale(1f)
    }

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
    }

    private fun check(taille: Boolean, everyday: Boolean = false, content: @Composable () -> Unit) {
        if (!taille) RuntimeEnvironment.setFontScale(1.3f)
        I18n.everyday = everyday
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(if (taille) 1.3f else 1f) { PocketStudioTheme { Column(Modifier.testTag("rep_mots")) { content() } } }
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            CutWords.under(compose, "rep_mots").mapTo(problems) { "${l.code}: $it" }
            splitLabels(compose, "rep_mots").mapTo(problems) { "${l.code}: $it" }
        }
        // The help dots' « ? » is ui-components' (Help.kt), out of this lot's files, told in docs/audits/ultra/rep-mots-rapport.md.
        // The folding section's title is no longer left out (S-mots-1: « Japonais et chinois à 130 % : le titre du volet des
        // pas n'est pas coupé. »).
        val mine = problems.distinct().filterNot { "help_" in it }
        assertTrue(mine.joinToString("\n"), mine.isEmpty())
    }

    @Composable
    private fun Live() = LiveScreen(LiveScreenUi(acidTechnoSong(), LiveState.on(0), clock = 468, playing = true), LiveActions())

    @Composable
    private fun Cut(mode: AutoCut) {
        val frames = 60L * BOARD_RATE
        val bar = 4 * 24_000L
        val cuts = remember { SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(2 * bar, 4 * bar)), auto = mode.name))) }
        val ui = remember { StemBoardUi("song", "Boys", frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext) }
        CutScreen(ui, remember { Shown(cuts) }, onClose = {}, model = remember { CutModel("song", frames, 120.0, 0.0, cuts, mode = mode) })
    }

    @Composable
    private fun Rhythm(simple: Boolean) = RhythmScreen(
        RhythmViewModel.starterProject(), TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), simple = simple,
    )

    @Composable
    private fun Add(simple: Boolean) =
        TrackAddChoices(onPick = { _, _ -> }, onDismiss = {}, modifier = Modifier.verticalScroll(rememberScrollState()), voice = {}, simple = simple, acid = {})

    @Test fun liveFont() = check(false) { Live() }
    @Test fun liveTaille() = check(true) { Live() }
    @Test fun cutPieceFont() = check(false) { Cut(AutoCut.Selection) }
    @Test fun cutPieceTaille() = check(true) { Cut(AutoCut.Selection) }
    @Test fun rhythmSimpleFont() = check(false, everyday = true) { Rhythm(true) }
    @Test fun rhythmSimpleTaille() = check(true, everyday = true) { Rhythm(true) }
    @Test fun rhythmProFont() = check(false) { Rhythm(false) }
    @Test fun rhythmProTaille() = check(true) { Rhythm(false) }
    @Test fun addSimpleFont() = check(false, everyday = true) { Add(true) }
    @Test fun addSimpleTaille() = check(true, everyday = true) { Add(true) }
    @Test fun addProFont() = check(false) { Add(false) }
    @Test fun addProTaille() = check(true) { Add(false) }
}
