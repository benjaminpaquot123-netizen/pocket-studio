package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Remix v37.4, n° 4 (Benjamin's report on v37.3, « Découper »):
 * (a) « Le nombre de bouts affiché change quand je coupe ou enlève un bout. » The tag cut_count carried no text (the
 *     « TES BOUTS · 13 » was read elsewhere), so nothing saw the count change.
 * (b) « L'aide "Pince pour zoomer" se lit sur une ligne normale », never letter by letter in a column beside the overview.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CutScreenReadableTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val bar = 4 * 24_000L

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
    }

    private fun show(): CutModel {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, (0 until 6).map { CutPiece(it * 2 * bar, (it * 2 + 1) * bar) }, auto = "Phrases")))
        val ui = StemBoardUi("song", "Ma chanson préférée", frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext)
        lateinit var model: CutModel
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    model = remember { CutModel("song", frames, 120.0, 0.0, cuts, mode = AutoCut.Phrases) }
                    CutScreen(ui, remember { Shown(cuts) }, onClose = {}, model = model)
                }
            }
        }
        compose.waitForIdle()
        return model
    }

    private fun count(): String =
        compose.onNodeWithTag("cut_count").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("") { it.text }

    @Test @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun theCountOfPiecesIsReadOnItsTagAndChanges() {
        val model = show()
        val before = count()
        assertTrue("cut_count says no number of pieces: « $before »", before.contains("6"))
        compose.runOnIdle { model.cursor = bar / 2; check(model.remove()) }
        compose.waitForIdle()
        val after = count()
        assertTrue("the count did not change after « Enlever »: « $before » then « $after »", after != before && after.contains("5") && model.pieces.size == 5)
    }

    private fun pinchHintOnOneLine() {
        show()
        val hint = tr("Pince pour zoomer")
        val nodes = compose.onAllNodesWithText(hint, useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("« $hint » shown once", 1, nodes.size)
        val r = nodes.single().layoutInfo
        val lineHeight = with(compose.density) { 32.dp.toPx() * fontScale }
        assertTrue("« $hint » takes ${r.height} px for one line (${r.width} px wide): broken over lines", r.height <= lineHeight)
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun thePinchHintReadsOnOneLineOnAPhone() = pinchHintOnOneLine()

    @Test @Config(qualifiers = "w800dp-h360dp-xxhdpi")
    fun thePinchHintReadsOnOneLineLyingDown() = pinchHintOnOneLine()

    /** A small phone lying down (or a split screen): the 360 dp side column left the curve's column next to nothing. */
    @Test @Config(qualifiers = "w480dp-h420dp-xxhdpi")
    fun thePinchHintReadsOnOneLineOnASmallScreenLyingDown() = pinchHintOnOneLine()

    @Test @Config(qualifiers = "w360dp-h800dp-xxhdpi", fontScale = 1.5f)
    fun thePinchHintReadsOnOneLineInBigText() = pinchHintOnOneLine()
}
