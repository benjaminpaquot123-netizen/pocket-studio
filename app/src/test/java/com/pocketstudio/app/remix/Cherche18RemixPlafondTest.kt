package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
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

/** CHERCHE-18, zone remix (red tests, nothing repaired): a stem holds 64 pieces at most, and the cut screen never says so. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cherche18RemixPlafondTest {
    @get:Rule val compose = createComposeRule()

    private val bar = 4 * 24_000L
    /** 100 bars at 120 BPM: three minutes and twenty seconds. */
    private val frames = 100 * bar

    private inner class Board(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        var kept = start
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange>? =
            SongCutFinder.find(Song(), WorkshopTestKit.Edits(), stem, mode, from, to)
    }

    private inner class Song : StemSource {
        override val frames = this@Cherche18RemixPlafondTest.frames
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean) = FloatArray(count.toInt() * 2) { 0.3f }
    }

    private fun show(pieces: List<CutPiece>): CutModel {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, pieces, auto = "Phrases")))
        val model = CutModel("song", frames, 120.0, 0.0, cuts, mode = AutoCut.Phrases).also { it.stem = VOCALS_STEM }
        val peaks = StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) { 0.3f } } }
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val board = Board(cuts)
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, model = model) } }
        compose.waitForIdle()
        return model
    }

    private fun said() = compose.onAllNodesWithTag("cut_message", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun barsOnALongSongReachItsEndOrSayTheyStop() {
        val model = show(listOf(CutPiece(0, 10 * bar)))
        compose.onNodeWithTag("cut_auto").performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.Bars.ordinal}").performClick()
        compose.waitForIdle()
        assertTrue("« Mesures » cut the first ${model.pieces.last().end / bar} bars out of 100, without a word", model.pieces.last().end == frames || said())
    }

    @Test
    fun aCutWithSixtyFourPiecesIsMadeOrRefusedInWords() {
        val model = show((0 until 64).map { CutPiece(it * bar, (it + 1) * bar) })
        compose.runOnIdle { model.cursor = 10 * bar + 2 * 24_000L }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        assertTrue("« Couper ici » did nothing and said nothing", model.pieces.size == 65 || said())
    }

    @Test
    fun attacksOnTheBeginningKeepTheEndsPieces() {
        // 60 pieces; bars 1 to 8 on screen, cut finer: the last pieces of the song, out of sight, must stay (or be said).
        val model = show((0 until 60).map { CutPiece(it * bar, (it + 1) * bar) })
        val fine = (0 until 32).map { (it * 24_000L) until ((it + 1) * 24_000L) }
        compose.runOnIdle { model.applyAuto(AutoCut.Attacks, 0L, 8 * bar, fine) }
        compose.waitForIdle()
        assertTrue("the song's last pieces went: it ends at bar ${model.pieces.last().end / bar}, not 60", model.pieces.last().end == 60 * bar || said())
    }
}
