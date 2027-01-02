package com.pocketstudio.app.remix

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-55, S-55-3: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P55PadPrisTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aBusyLivePadIsNamedByItsPageAndNumber() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        board.pads = List(16) { if (it == 0) "Kick" else null }
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        compose.onNodeWithTag("workshop_tile_${board.store.pieces("a").first().id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.onNodeWithTag("workshop_pad_0").performClick()
        compose.onNodeWithTag("workshop_pad_busy").assertExists()
        assertTrue(compose.onAllNodes(hasText("Déjà sur le pad A1 : « Kick ».")).fetchSemanticsNodes().isNotEmpty())
    }
}
