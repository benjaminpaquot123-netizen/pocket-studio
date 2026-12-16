package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow

/** Lot REMIX-RETOUCHES (tour 9): the cut screen of a made-up minute at 120 BPM, its pieces two bars each. */
internal object CutTestKit {
    private const val BAR = 4 * 24_000L

    /** Records what the screen asked to hear; [state] says what plays, as the engine would. */
    class Board(start: SongCuts) : StemBoardActions by NoStemBoardActions {
        var kept = start
        val played = mutableListOf<StemSelection>()
        var stops = 0
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = kept
        override fun saveCuts(cuts: SongCuts) { kept = cuts }
        override fun play(sel: StemSelection) { played += sel; state.value = state.value.copy(playing = sel) }
        override fun play(sel: StemSelection, loop: Boolean) = play(sel)
        override fun stop() { stops++; state.value = state.value.copy(playing = null) }
    }

    fun cuts(pieces: Int, stem: Int = VOCALS_STEM) = SongCuts(
        "song",
        listOf(StemCuts(stem, (0 until pieces).map { CutPiece(it * 2 * BAR, (it + 1) * 2 * BAR) }, auto = "Phrases")),
    )

    fun model(cuts: SongCuts, stem: Int = VOCALS_STEM) =
        CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, cuts, mode = AutoCut.Phrases).also { it.stem = stem }

    /** The cut screen in a [widthDp] × [heightDp] frame tagged « frame », at a [scale] font. */
    @Composable
    fun Screen(board: Board, model: CutModel, heightDp: Int, scale: Float = 1f, widthDp: Int = 411) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
            PocketStudioTheme {
                Box(Modifier.size(widthDp.dp, heightDp.dp).testTag("frame")) {
                    CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model)
                }
            }
        }
    }
}
