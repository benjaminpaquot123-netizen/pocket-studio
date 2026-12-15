package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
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

    // Not hasVisualOverflow: the layout GetTextLayoutResult hands back lays its paragraph out at the slot's width
    // (768 px for « Sur un pad », drawn 296 px wide), so its width flag says « cut » for every short line.
    // A line is cut when it is ellipsized, runs out of height, or needs more width than it was drawn with.
    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f)

    private fun cutTexts(tag: String) = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().filter { cut(layout(it)) }.map { it.config[SemanticsProperties.Text].joinToString() }

    // Not boundsInRoot: it is clipped by the scrolling parent, so a button half under the screen's edge keeps only
    // its visible half and « fits ». Where the node is laid out, and its whole size, are not clipped.
    private fun offScreen(vararg tags: String): List<String> {
        val root = compose.onRoot().fetchSemanticsNode().size
        return tags.filter {
            val n = compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode()
            val p = n.positionInRoot
            p.y < 0f || p.x < 0f || p.y + n.size.height > root.height + 0.5f || p.x + n.size.width > root.width + 0.5f
        }
    }

    /** The screen check is checked too: it sees a button under the fold of a scrolling column, not one at its top. */
    @Test
    fun theScreenCheckSeesAButtonBelowTheFold() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Text("Annuler", modifier = Modifier.testTag("probe_top"))
                    Spacer(Modifier.height(400.dp))
                    Text("Annuler", modifier = Modifier.height(48.dp).testTag("probe_fold"))
                    Spacer(Modifier.height(400.dp))
                    Text("Annuler", modifier = Modifier.testTag("probe_below"))
                }
            }
        }
        compose.waitForIdle()
        assertEquals(listOf("probe_fold", "probe_below"), offScreen("probe_top", "probe_fold", "probe_below"))
    }

    private fun check(shot: String) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 4)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize().background(Neon.Background)) { WorkshopScreen(board, listOf(set), onClose = {}) } }
        }
        val piece = board.store.pieces("a").first()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        board.state.value = board.state.value.copy(message = "« Voix 1 » est sur le pad live 5.", landed = Landing(sel, Landing.Kind.PAD, pad = 4))
        compose.waitForIdle()
        val list = compose.onNodeWithTag("workshop_list").fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("workshop_dock").fetchSemanticsNode().boundsInRoot
        assertTrue("dock $dock right of the shelf $list", dock.left >= list.right - 1f)
        val cutOnes = cutTexts("workshop_dock")
        // W8 + W11: the 6 s banner is seen without scrolling, its two ways out whole on the screen.
        val offScreen = offScreen("workshop_banner_undo", "workshop_banner_go")
        compose.onRoot().captureRoboImage("build/remix-1215/$shot", roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record))
        assertTrue("cut: $cutOnes", cutOnes.isEmpty())
        assertTrue("off the screen: $offScreen", offScreen.isEmpty())
    }

    /** The measure is checked before it measures: it sees a cut line, and passes a short one in a wide slot. */
    @Test
    fun theDetectorSeesACutLineAndPassesAWholeOne() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.testTag("probe")) {
                    Text("Dans le morceau", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(40.dp))
                    Text("Dans le morceau", maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, modifier = Modifier.width(40.dp))
                    Text("Dans le morceau", maxLines = 2, modifier = Modifier.width(60.dp).height(16.dp))
                    Text("Annuler", maxLines = 1, modifier = Modifier.width(300.dp))
                }
            }
        }
        compose.waitForIdle()
        assertEquals(List(3) { "Dans le morceau" }, cutTexts("probe"))
    }

    @Test
    @Config(fontScale = 1.3f)
    fun atOnePointThreeTheShelfIsLeftTheTargetsRightNothingCut() = check("workshop_landscape_130.png")

    @Test
    @Config(fontScale = 1.5f)
    fun atOnePointFiveTheShelfIsLeftTheTargetsRightNothingCut() = check("workshop_landscape_150.png")
}
