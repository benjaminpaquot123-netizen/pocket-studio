package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix code 1215, R5: « Le bandeau « N bouts rangés dans l'atelier » ne parle que d'une coupe faite : ouvrir une
 * autre chanson qui a plus de bouts ne l'affiche pas. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class CutShelvedPerSongTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun anotherSongWithMorePiecesIsNotNews() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 4)
        var ui by mutableStateOf(BoardTestKit.ui("a", "Chanson A"))
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, onWorkshop = {}) } }
        compose.onNodeWithTag("cut_shelved").assertDoesNotExist()
        compose.runOnIdle { ui = BoardTestKit.ui("b", "Chanson B") }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_shelved").assertDoesNotExist()
    }

    @Test
    fun theBannerOfASongDoesNotStayOnTheNext() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 1)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 1)
        var ui by mutableStateOf(BoardTestKit.ui("a", "Chanson A"))
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { CutScreen(ui, board, onClose = {}, onWorkshop = {}) } }
        compose.mainClock.advanceTimeBy(500)
        compose.runOnIdle { WorkshopTestKit.seed(board.store, "a", "Chanson A", 3) }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("cut_shelved").assertExists()
        compose.runOnIdle { ui = BoardTestKit.ui("b", "Chanson B") }
        compose.mainClock.advanceTimeBy(500)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("cut_shelved").assertDoesNotExist()
    }
}
