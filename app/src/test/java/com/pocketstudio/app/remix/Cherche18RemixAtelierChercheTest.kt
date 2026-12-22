package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.ShelfPiece
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red test, nothing repaired): the workshop's search under a filter. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RemixAtelierChercheTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun search(filter: String?): ShelfPiece {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val piece = board.store.pieces("a").first()
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}) } }
        filter?.let { compose.onNodeWithTag("workshop_filter_$it").performClick() }
        compose.onNodeWithTag("workshop_search").performTextInput(piece.name)
        compose.waitForIdle()
        return piece
    }

    @Test
    fun aPieceHiddenByAFilterIsNotSaidMissing() {
        val piece = search("drums")
        val said = compose.onNodeWithTag("workshop_filter_empty").fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
        assertFalse("a piece is called « ${piece.name} », and the workshop says: $said", said.contains("ne s'appelle"))
    }

    @Test
    fun theSameSearchWithoutFilterFindsIt() {
        val piece = search(null)
        compose.onNodeWithTag("workshop_tile_${piece.id}").assertExists()
    }
}
