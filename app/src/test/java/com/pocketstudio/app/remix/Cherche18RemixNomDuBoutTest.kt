package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red test, nothing repaired): the name a piece really has. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixNomDuBoutTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** Two pieces, the first « Refrain », the second named [had]; « Refrain » is typed on the second: the field and the piece's name. */
    private fun typedRefrainOver(had: String?): Pair<String, String> {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val (first, second) = board.store.pieces("a").map { it.id }
        board.store.rename("a", first, "Refrain")
        if (had != null) board.store.rename("a", second, had)
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        compose.onNodeWithTag("workshop_more_$second").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet_name").performTextReplacement("Refrain")
        compose.onNodeWithTag("piece_sheet_name").performImeAction()
        compose.waitForIdle()
        val field = compose.onNodeWithTag("piece_sheet_name").fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)!!.text
        return field to board.store.pieces("a").first { it.id == second }.name
    }

    @Test
    fun theFieldSaysTheNumberANewNameWasGiven() = assertEquals("Refrain 2" to "Refrain 2", typedRefrainOver(null))

    @Test
    fun theFieldSaysTheNameThePieceKept() = assertEquals("Refrain 2" to "Refrain 2", typedRefrainOver("Refrain 2"))
}
