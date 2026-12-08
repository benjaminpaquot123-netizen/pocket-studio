package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/**
 * CMA-10 (tour 6, Ba-3): « Quand j'ai choisi des morceaux, je vois comment en retirer un. » With two pieces chosen, the
 * send bar said « 2 bouts choisis · 0:07 au total » and nothing told how to take one back; a « Tout retirer » button sits
 * beside that count and unticks them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cma10UnchooseTest {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val bar = 4 * 24_000L

    private class Board(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        var kept = start
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
    }

    private val cuts = SongCuts(
        "song",
        listOf(StemCuts(VOCALS_STEM, (0 until 4).map { CutPiece(it * 2 * bar, (it + 1) * 2 * bar) }, chosen = listOf(1, 2), auto = "Phrases")),
    )

    private val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext)

    @Test
    fun withPiecesChosenAButtonTakesThemBack() {
        val model = CutModel("song", frames, 120.0, 0.0, cuts, mode = AutoCut.Phrases)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(900.dp)) { CutScreen(ui, Board(cuts), onClose = {}, model = model) }
            }
        }
        compose.waitForIdle()
        assertEquals(listOf(1, 2), model.chosen)
        compose.onNodeWithTag("cut_unchoose").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals("« Tout retirer » unticks the chosen pieces", emptyList<Int>(), model.chosen)
    }
}
