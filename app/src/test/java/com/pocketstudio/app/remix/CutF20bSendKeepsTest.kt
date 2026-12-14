package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.WholeWordsAutoSize
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Lot F20-B, CMA-06 (tour 6, seat E c #24, pt-BR, phone, text at 200 %, Mode simple): a piece sent « Numa faixa » while
 * the cut screen is open; its message comes then, not on arrival. The stems' chips stay in view (Voz, Bateria) and the
 * four send buttons keep their words, whole, without a scroll of the user's.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class CutF20bSendKeepsTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val bar = 4 * 24_000L

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
        override fun sendPieces(pieces: List<StemSelection>, to: StemDestination) {
            state.value = state.value.copy(message = "“Voz 1” está numa nova faixa de áudio, no compasso 3.")
        }
    }

    private fun show(height: Dp, fontScale: Float) {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(2 * bar, 4 * bar)), auto = "Selection")))
        val ui = StemBoardUi("song", "Ma chanson préférée", frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxWidth().height(height)) {
                        val model = remember { CutModel("song", frames, 120.0, 0.0, cuts, mode = AutoCut.Selection) }
                        CutScreen(ui, remember { Shown(cuts) }, onClose = {}, model = model)
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun whole(text: String): Boolean = compose.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().let { all ->
        all.isNotEmpty() && all.all { n ->
            val results = ArrayList<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            results.isEmpty() || WholeWordsAutoSize.fits(results.first(), text)
        }
    }

    private fun sendOnATrackThenLook(height: Dp, fontScale: Float) {
        I18n.lang = Lang.PT_BR
        show(height, fontScale)
        val send = compose.onNodeWithTag("cut_to_track", useUnmergedTree = true)
        runCatching { send.performScrollTo() }
        compose.waitForIdle()
        send.performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        for (tag in listOf("cut_message", "cut_stem_0", "cut_stem_3", "cut_to_pads", "cut_to_live", "cut_to_library", "cut_to_track")) {
            compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
        }
        for (word in listOf("Nos pads", "No Live", "Guardar", "Numa faixa")) assertTrue("« $word » gone or cut once the piece is on a track", whole(word))
    }

    @Test
    fun theChipsAndTheWordsStayAfterASendAtTwiceTheText() = sendOnATrackThenLook(430.dp, 2f)

    @Test
    fun theChipsAndTheWordsStayAfterASendAtTheUsualText() = sendOnATrackThenLook(480.dp, 1f)

    @After
    fun french() {
        I18n.lang = Lang.FR
    }
}
