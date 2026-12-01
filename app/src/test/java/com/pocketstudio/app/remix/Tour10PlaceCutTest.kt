package com.pocketstudio.app.remix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import kotlinx.coroutines.flow.MutableStateFlow
import com.pocketstudio.model.i18n.I18n
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** Tour 10, lot T10-PLACE: the cut screen, each test one acceptance phrase. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Tour10PlaceCutTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.everyday = false
    }

    private val frames = 145L * BOARD_RATE
    private val bpm = 113.0
    private val bar = 4 * 60.0 / bpm * BOARD_RATE
    private val peaks = StemPeakSource { StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.5f } } }
    private fun ui() = StemBoardUi("song", "Ma chanson", frames, bpm, 0.0, peaks, peaksContext = EmptyCoroutineContext)

    /** Nine pieces: three rows of tiles, more than the list's room on a phone. */
    private val cuts = run {
        val pieces = (0 until 9).map { k -> CutPiece(Math.round((4 + 2 * k) * bar), Math.round((5.5 + 2 * k) * bar)) }
        SongCuts("song", listOf(StemCuts(3, pieces, chosen = listOf(2, 3, 5), auto = "Phrases")))
    }

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
    }

    @Composable
    private fun screen() {
        val actions = remember { Shown(cuts) }
        val model = remember { CutModel("song", frames, bpm, 0.0, cuts, mode = AutoCut.Phrases) }
        val view = rememberStemBoardView(ui())
        CutScreen(ui(), actions, onClose = {}, model = model, view = view)
        LaunchedEffect(view.width) {
            if (view.width > 0f && !view.zoomedIn) {
                view.zoomBy((frames / (7.2 * bar)).toFloat(), 0f)
                view.scrollBy(-view.x(Math.round(12.2 * bar)))
            }
        }
    }

    /** mo28: « Sur Découper, les tuiles 4 à 6 ne passent pas sous la rangée Phrases / Au temps, ou un fondu montre la suite. » */
    @Test
    fun piecesThatGoOnFadeAtTheBottom() {
        compose.setContent { PocketStudioTheme { screen() } }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_piece_8", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("cut_pieces_more", useUnmergedTree = true).assertExists()
    }

    /** mo26: « En Mode simple : pas de Hz, pas de dB, pas de "mes." » (the bars on screen, over the curve). */
    @Test
    fun simpleModeSaysBarsInFull() {
        I18n.everyday = true
        compose.setContent { PocketStudioTheme { screen() } }
        compose.waitForIdle()
        val said = compose.onAllNodes(hasAnyAncestor(hasTestTag("cut_part")) or hasTestTag("cut_part"), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { it.config.getOrElse(SemanticsProperties.Text) { emptyList() } }.joinToString(" ") { it.text }
        assertFalse("« $said »", said.contains("mes.", ignoreCase = true))
        assertTrue("« $said »", said.startsWith("Mesures ", ignoreCase = true))
    }
}
