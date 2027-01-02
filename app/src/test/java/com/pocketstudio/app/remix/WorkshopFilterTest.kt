package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Remix audit 1215, W4: « Les filtres Voix, Batterie, Basse, Reste, Récents et la recherche par nom trient mes bouts. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopFilterTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aTrackFilterShowsItsPiecesOnlyAndTheSearchFindsANameWhateverItsCase() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2, stem = 0)
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val drums = board.store.pieces("a", 0)
        val voice = board.store.pieces("a", VOCALS_STEM)
        board.store.rename("a", voice.first().id, "Refrain cri")
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        compose.onNodeWithTag("workshop_filter_drums").performClick()
        drums.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
        voice.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertDoesNotExist() }
        compose.onNodeWithTag("workshop_filter_all").performClick()
        (drums + voice).forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
        compose.onNodeWithTag("workshop_search").performTextInput("CRI")
        compose.onNodeWithTag("workshop_tile_${voice.first().id}").assertExists()
        (drums + voice.drop(1)).forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertDoesNotExist() }
    }
}
