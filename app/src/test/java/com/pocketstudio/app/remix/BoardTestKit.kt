package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.text.TextLayoutResult
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Lot REMIX-RETOUCHES (tour 9): what the board's and the cut's layout tests share. A synthetic song only (no real one):
 * one minute at 120 BPM, its curves made up.
 */
internal object BoardTestKit {
    const val FRAMES = 60L * BOARD_RATE

    /**
     * The room the « Tableau des pistes » has in Pro, Guide open, on a 640 dp phone: the « Sons » header and its tabs
     * (about 104 dp), the Guide's 208 dp panel and the 48 dp thumb bar (AppRoot.guidePanelHeightDp) leave about 280 dp;
     * 256 dp here, the system bar taken off too.
     */
    const val PRO_GUIDE_HEIGHT_DP = 256

    private val peaks = StemPeakSource { stem ->
        StemPeaks.of(FRAMES, 1) { start, count -> FloatArray(count) { i -> 0.2f + 0.1f * (((start + i) / 5000 + stem) % 7) } }
    }

    fun ui(setId: String = "song", title: String = "Ma chanson") = StemBoardUi(setId, title, FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)

    class Actions : StemBoardActions by NoStemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
    }

    /** The node's whole box in the root, not clipped by the list that holds it. */
    fun SemanticsNodeInteraction.wholeBox(): Rect {
        val n = fetchSemanticsNode()
        return Rect(n.positionInRoot, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))
    }

    /** How many lines the text node lays out. */
    fun SemanticsNodeInteraction.lines(): Int {
        val out = mutableListOf<TextLayoutResult>()
        fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        return out.single().lineCount
    }
}
