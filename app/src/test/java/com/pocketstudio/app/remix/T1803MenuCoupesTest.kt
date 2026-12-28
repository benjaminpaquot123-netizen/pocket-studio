package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-035: « J'ouvre l'atelier : je n'y vois que les bouts que j'ai demandés. », those chosen in the « Coupes » menu among them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1803MenuCoupesTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun phrasesChosenInTheMenuAreAskedForEvenWhenTheScreenHadMadeThem() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val phrases = listOf(0L until 2 * BAR, 2 * BAR until 4 * BAR)
        val model = CutModel("a", FRAMES, 120.0, 0.0, SongCuts("a", emptyList()), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        model.firstCuts(AutoCut.Phrases, 0L, FRAMES, phrases)
        model.ensureSpan()
        compose.setContent { T1803Kit.Screen(board, model, 800, 1f, 411) }
        compose.runOnIdle { assertEquals("only looked at", 0, board.store.pieces("a").size) }
        compose.onNodeWithTag("cut_auto").performScrollTo().performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.entries.indexOf(AutoCut.Phrases)}").performClick()
        compose.runOnIdle {
            assertEquals(AutoCut.Phrases, model.mode)
            assertEquals(phrases.map { it.first to it.last + 1 }, board.store.pieces("a").map { it.start to it.end }.sortedBy { it.first })
        }
    }

    /** ↶ takes the choice back alone: the end pulled just before stays where it was pulled. */
    @Test
    fun oneUndoTakesBackThePhrasesChosenAndNotTheEndPulledBefore() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        val phrases = listOf(0L until 2 * BAR, 2 * BAR until 4 * BAR)
        val model = CutModel("a", FRAMES, 120.0, 0.0, SongCuts("a", emptyList()), {}, mode = AutoCut.Selection, shelf = board.store, title = "Chanson A")
            .also { it.stem = VOCALS_STEM }
        model.firstCuts(AutoCut.Phrases, 0L, FRAMES, phrases)
        model.ensureSpan()
        compose.setContent { T1803Kit.Screen(board, model, 800, 1f, 411) }
        compose.runOnIdle { model.setSpanEdge(end = true, at = 3 * BAR) }
        compose.onNodeWithTag("cut_auto").performScrollTo().performClick()
        compose.onNodeWithTag("cut_auto_${AutoCut.entries.indexOf(AutoCut.Phrases)}").performClick()
        compose.runOnIdle {
            model.undo()
            assertEquals("back in « Un bout »", AutoCut.Selection, model.mode)
            assertEquals("the end pulled stays", 3 * BAR, model.span?.end)
        }
    }
}
