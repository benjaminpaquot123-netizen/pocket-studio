package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-PAQUET-56, after P-49 (S-46-5): a message on « Tableau des pistes » never lies over « Retour », wherever the
 * page is slid. That the card's actions stay in reach too is P49BoardTest's.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class RepPaquet56BoardTest {
    @get:Rule val compose = createComposeRule()

    private val view = StemBoardView(BoardTestKit.FRAMES)

    @Test fun backStaysClearOfAMessageInPro() = backIsClear(411, BoardTestKit.PRO_GUIDE_HEIGHT_DP, 1f)

    @Test fun backStaysClearOfAMessageInProLargeText() = backIsClear(360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, 1.3f)

    @Test fun backStaysClearOfAMessageOnATallPage() = backIsClear(411, 640, 1.3f)

    /** The largest text of the phone: a line of the message is seen wherever the page is slid, « Retour » still clear. */
    @Test fun theMessageIsReadInProLargestText() = backIsClear(360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, 2f, see = true)

    private fun page(): SemanticsNode {
        var n: SemanticsNode? = compose.onNodeWithTag("board_to_pad", useUnmergedTree = true).fetchSemanticsNode()
        while (n != null) {
            if (n.config.getOrElseNullable(SemanticsProperties.VerticalScrollAxisRange) { null } != null) return n
            n = n.parent
        }
        error("nothing scrolls around the actions")
    }

    private fun slide(px: Float) {
        compose.runOnIdle { page().config[SemanticsActions.ScrollBy].action!!(0f, px) }
        compose.waitForIdle()
    }

    private fun backIsClear(width: Int, height: Int, scale: Float, see: Boolean = false) {
        val actions = BoardTestKit.Actions()
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(width.dp, height.dp).testTag("frame")) {
                        StemBoard(BoardTestKit.ui("song"), actions, onClose = {}, view = view, onCut = {}, onDrums = null, onSee = {}.takeIf { see })
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(3, 4 * 24_000L, 40 * 24_000L) }
        compose.runOnIdle {
            actions.state.value = StemBoardState(message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", placed = 2, landed = Landing(StemSelection("song", 3, 4 * 24_000L, 40 * 24_000L), Landing.Kind.TRACK, part = "Refrain").takeIf { see })
        }
        compose.waitForIdle()
        val range = page().config[SemanticsProperties.VerticalScrollAxisRange]
        slide(-100_000f)
        val under = mutableListOf<Int>()
        val squeezed = mutableListOf<Int>()
        var last = -1f
        while (range.value() != last) {
            val back = compose.onNodeWithTag("board_close", useUnmergedTree = true).wholeBox()
            if (back.overlaps(compose.onNodeWithTag("board_answer").wholeBox())) under += range.value().toInt()
            val seen = compose.onNodeWithTag("board_message", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            if (seen.height < with(compose.density) { 16.dp.toPx() }) squeezed += range.value().toInt()
            last = range.value()
            slide(16 * compose.density.density)
        }
        assertEquals("« Retour » is under the message with the page slid by (px)", emptyList<Int>(), under)
        assertEquals("the message is squeezed with the page slid by (px)", emptyList<Int>(), squeezed)
    }
}
