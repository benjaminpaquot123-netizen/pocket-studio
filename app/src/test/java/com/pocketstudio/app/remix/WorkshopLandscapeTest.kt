package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W11: « En paysage, l'étagère est à gauche et les cibles à droite ; à 1,5, rien n'est coupé. »
 * Turned sideways, the workshop was one long column: the targets fell below the fold, under the shelf.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h420dp-land-xxhdpi")
class WorkshopLandscapeTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun layout(node: SemanticsNode): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    private fun cut(l: TextLayoutResult) = l.hasVisualOverflow || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f)

    private fun check(shot: String) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 4)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        val piece = board.store.pieces("a").first()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        board.state.value = board.state.value.copy(message = "« Voix 1 » est sur le pad live 5.", landed = Landing(sel, Landing.Kind.PAD, pad = 4))
        compose.waitForIdle()
        val list = compose.onNodeWithTag("workshop_list").fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("workshop_dock").fetchSemanticsNode().boundsInRoot
        assertTrue("dock $dock right of the shelf $list", dock.left >= list.right - 1f)
        val cutOnes = listOf("workshop_dock", "workshop_banner").flatMap { tag ->
            compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes().filter { cut(layout(it)) }.map { it.config[SemanticsProperties.Text].joinToString() }
        }
        compose.onRoot().captureRoboImage("build/remix-1215/$shot", roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record))
        assertTrue("cut: $cutOnes", cutOnes.isEmpty())
    }

    @Test
    @Config(fontScale = 1.3f)
    fun atOnePointThreeTheShelfIsLeftTheTargetsRightNothingCut() = check("workshop_landscape_130.png")

    @Test
    @Config(fontScale = 1.5f)
    fun atOnePointFiveTheShelfIsLeftTheTargetsRightNothingCut() = check("workshop_landscape_150.png")
}
