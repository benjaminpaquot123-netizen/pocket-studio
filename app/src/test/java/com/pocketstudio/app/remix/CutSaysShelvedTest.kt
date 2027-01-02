package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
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

/** Remix audit 1215, W2: « Après une coupe, un bandeau dit « 4 bouts rangés dans l'atelier · Voir ». » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class CutSaysShelvedTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aCutSaysWhereThePiecesAreAndSeeOpensTheWorkshop() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "song", "Ma chanson", 3)
        val model = CutModel("song", BoardTestKit.FRAMES, 120.0, 0.0, board.store.cutsOf("song")!!, mode = AutoCut.Phrases, shelf = board.store, title = "Ma chanson")
        var opened = 0
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), board, onClose = {}, model = model, onWorkshop = { opened++ }) } }
        // Nothing said on arrival: the pieces already there are not news.
        compose.onNodeWithTag("cut_shelved").assertDoesNotExist()
        compose.runOnIdle { model.cutHere(WorkshopTestKit.BAR) }
        // V1-204 (C18T-39) replaces the count of the whole workshop: « Je range des bouts : le message et le titre
        // annoncent le même nombre. » The title counts the pieces of the stem shown.
        val held = compose.runOnIdle { board.store.shelf.value.song("song")!!.pieces.size }
        assertTrue("a cut adds to the shelf ($held)", held > 3)
        val titled = compose.runOnIdle { model.pieces.size }
        compose.onNodeWithTag("cut_shelved").assertTextContains("$titled bouts rangés dans l'atelier", substring = true)
        compose.onNodeWithTag("cut_shelved_see").performClick()
        assertEquals(1, opened)
    }
}
