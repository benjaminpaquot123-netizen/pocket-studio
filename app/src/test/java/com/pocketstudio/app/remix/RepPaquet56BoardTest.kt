package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * page is slid, and one with « Voir » leaves the card's actions in reach (without « Voir »: P49BoardTest's).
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

    @Test fun everyActionIsReachableUnderAMessageWithSeeInPro() = reachable(411, 1f)

    @Test fun everyActionIsReachableUnderAMessageWithSeeInProLargeText() = reachable(360, 1.3f)

    @Test fun everyActionIsReachableUnderAMessageWithSeeInProLargestText() = reachable(360, 2f)

    /** No stretch chosen: « Découper » and its neighbour, under what the board last said. */
    @Test fun everyActionIsReachableUnderAMessageWithNoStretchInProLargestText() = reachable(360, 2f, chosen = false)

    @Test fun everyActionIsReachableUnderAMessageWithSeeOnAShortPage() = reachable(360, 1f, height = 400)

    @Test fun everyActionIsReachableUnderAMessageWithSeeOnAShortPageLargestText() = reachable(360, 2f, height = 480)

    private fun page(): SemanticsNode {
        var n: SemanticsNode? = compose.onNodeWithTag("board_chop", useUnmergedTree = true).fetchSemanticsNode()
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

    private fun say(width: Int, height: Int, scale: Float, see: Boolean, chosen: Boolean = true) {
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
        if (chosen) compose.runOnIdle { view.select(3, 4 * 24_000L, 40 * 24_000L) }
        compose.runOnIdle {
            actions.state.value = StemBoardState(message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».", placed = 2, landed = Landing(StemSelection("song", 3, 4 * 24_000L, 40 * 24_000L), Landing.Kind.TRACK, part = "Refrain").takeIf { see })
        }
        compose.waitForIdle()
    }

    /**
     * The page slid from one end to the other: each action is, somewhere, clear of the message, and whole (or as much of it
     * as the page ever shows at once: at 200 % in Pro « Découper la voix en phrases » is taller than what scrolls there).
     */
    private fun reachable(width: Int, scale: Float, chosen: Boolean = true, height: Int = BoardTestKit.PRO_GUIDE_HEIGHT_DP) {
        say(width, height, scale, see = true, chosen = chosen)
        val stretch = listOf(
            "board_play", "board_fade_small", "board_fade_medium", "board_fade_none", "board_to_pad", "board_to_track", "board_to_live",
            "board_to_pad_pick", "board_to_instrument",
        )
        val left = ((if (chosen) stretch else emptyList()) + listOf("board_chop", "board_cut")).toMutableSet()
        val range = page().config[SemanticsProperties.VerticalScrollAxisRange]
        val frame = compose.onNodeWithTag("frame").wholeBox()
        slide(-100_000f)
        val window = page().boundsInRoot.height
        var last = -1f
        val cut = mutableListOf<Int>()
        while (range.value() != last) {
            if (lineSeen(scale) < 1f) cut += range.value().toInt()
            val answer = compose.onNodeWithTag("board_answer").wholeBox()
            val chip = compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot ?: Rect.Zero
            left.removeAll { tag ->
                val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
                val b = node.wholeBox()
                val seen = node.fetchSemanticsNode().boundsInRoot
                seen.height >= minOf(b.height, window) - 1f && seen.bottom <= frame.bottom + 0.5f && !seen.overlaps(answer) && !seen.overlaps(chip)
            }
            last = range.value()
            slide(4 * compose.density.density)
        }
        assertEquals("under the message wherever the page is slid, until « OK »", emptySet<String>(), left)
        assertEquals("a line of the message is cut with the page slid by (px)", emptyList<Int>(), cut)
    }

    /** How much of a line of the message is seen (1: a whole one, or more). */
    private fun lineSeen(scale: Float): Float {
        val seen = compose.onNodeWithTag("board_message", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return (seen.height + 1f) / with(Density(compose.density.density, scale)) { 20.sp.toPx() }
    }

    private fun backIsClear(width: Int, height: Int, scale: Float, see: Boolean = false) {
        say(width, height, scale, see)
        val range = page().config[SemanticsProperties.VerticalScrollAxisRange]
        slide(-100_000f)
        val under = mutableListOf<Int>()
        val squeezed = mutableListOf<Int>()
        var last = -1f
        while (range.value() != last) {
            val back = compose.onNodeWithTag("board_close", useUnmergedTree = true).wholeBox()
            if (back.overlaps(compose.onNodeWithTag("board_answer").wholeBox())) under += range.value().toInt()
            if (lineSeen(scale) < 1f) squeezed += range.value().toInt()
            last = range.value()
            slide(16 * compose.density.density)
        }
        assertEquals("« Retour » is under the message with the page slid by (px)", emptyList<Int>(), under)
        assertEquals("the message is squeezed with the page slid by (px)", emptyList<Int>(), squeezed)
    }
}
