package com.pocketstudio.app.remix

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

/** CHERCHE-18, zone remix (red test, nothing repaired): the workshop after the song opened by hand is deleted. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixAtelierSuiteTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The workshop of songs A and B; [touched] is unfolded by hand (null: nothing touched), then [deleted] goes. */
    private fun leftOpenAfter(touched: String?, deleted: String, kept: String) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 2)
        val stems = tmp.newFolder("stems")
        val sets = listOf(WorkshopTestKit.song(stems, "a", "Chanson A"), WorkshopTestKit.song(stems, "b", "Chanson B"))
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, sets), RemixActions(board = board)) } }
        compose.onNodeWithTag("workshop_door_b").performScrollTo().performClick()
        compose.waitForIdle()
        touched?.let { compose.onNodeWithTag("workshop_song_$it").performScrollTo().performClick() }
        compose.onNodeWithTag("workshop_song_delete_$deleted").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        compose.waitForIdle()
        assertTrue("the song is deleted", board.store.pieces(deleted).isEmpty())
        val piece = board.store.pieces(kept).first().id
        compose.onNodeWithTag("workshop_tile_$piece").assertExists("every song left is folded")
    }

    @Test
    fun theNextSongOpensWhenTheOneShownFirstIsDeleted() = leftOpenAfter(null, deleted = "b", kept = "a")

    @Test
    fun theNextSongOpensWhenTheOneTouchedIsDeleted() = leftOpenAfter("a", deleted = "a", kept = "b")
}
