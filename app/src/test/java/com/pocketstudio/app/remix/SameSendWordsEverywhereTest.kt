package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.AutoCut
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
 * Remix audit 1215, W5: « Je pose un bout en 2 gestes, par trois cibles qui portent les mêmes mots partout : « Sur un pad »,
 * « Dans le morceau », « Dans le Live ». » The cut screen and the board say them alike and in the same order; « Garder » is
 * gone, every cut piece being on the workshop's shelf by itself.
 *
 * It replaces the old words checked by CMA-06 (RecetteRobot: « Sur les pads », « Dans le Live », « Garder », « Sur une
 * piste »), CMA-14 (RecetteReprise: « Sur les pads » s'active), the board's « → Pad », « → Piste », « → Live » and
 * « Garder dans ma bibliothèque » (StemBoardScreenTest, BoardActionsVisibleTest) and the `cut_to_library` button the cut
 * tests listed (CutF20bSendKeepsTest, CutLeftThumbD2Test, CutStaleMessageTest, CutF50Test, CutBoutBigTextTest,
 * HelpCoverageTest). The tags `cut_to_pads`, `cut_to_track`, `cut_to_live` and `board_to_*` stay under the new words.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h890dp-xxhdpi")
class SameSendWordsEverywhereTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    private val words = listOf("Sur un pad", "Dans le morceau", "Dans le Live")

    @Test
    fun theCutScreenSaysTheThreeTargetsAndNoGarder() {
        val board = WorkshopTestKit.ShelfBoard(tmp.root)
        WorkshopTestKit.seed(board.store, "song", "Ma chanson", 3)
        val model = CutModel(
            "song", BoardTestKit.FRAMES, 120.0, 0.0, board.store.cutsOf("song")!!,
            mode = AutoCut.Phrases, shelf = board.store, title = "Ma chanson",
        )
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model) } }
        compose.waitForIdle()
        saidInOrder(listOf("cut_to_pads", "cut_to_track", "cut_to_live"))
        compose.onAllNodesWithTag("cut_to_library").assertCountEquals(0)
    }

    @Test
    fun theBoardSaysTheSameWordsInTheSameOrder() {
        val view = StemBoardView(BoardTestKit.FRAMES)
        compose.setContent {
            PocketStudioTheme { StemBoard(BoardTestKit.ui(), BoardTestKit.Actions(), onClose = {}, view = view, onCut = {}) }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(3, 4 * 48_000L, 12 * 48_000L) }
        compose.waitForIdle()
        saidInOrder(listOf("board_to_pad", "board_to_track", "board_to_live"))
        compose.onAllNodesWithTag("board_to_library").assertCountEquals(0)
    }

    /** Each button says its target's words, read left to right then top to bottom in the order of [words]. */
    private fun saidInOrder(tags: List<String>) {
        val boxes = tags.mapIndexed { i, tag ->
            val node = compose.onNodeWithTag(tag)
            node.assertTextContains(words[i])
            node.fetchSemanticsNode().boundsInRoot
        }
        for (i in 1 until boxes.size) {
            val (a, b) = boxes[i - 1] to boxes[i]
            val before = a.bottom <= b.top + 0.5f || (a.top < b.bottom && a.left < b.left)
            assertTrue("« ${words[i - 1]} » $a comes before « ${words[i]} » $b", before)
        }
    }
}
