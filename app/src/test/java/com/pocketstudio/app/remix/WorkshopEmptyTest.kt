package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W10: « L'atelier vide dit quoi faire et propose « Découper une chanson » ; un filtre qui ne
 * trouve rien propose « Tout montrer ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopEmptyTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun anEmptyWorkshopSaysWhatToDoAndItsButtonCuts() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        var cuts = 0
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}, onCut = { cuts++ }) } }
        compose.onNodeWithTag("workshop_empty").assertTextContains("Pas encore de bouts", substring = true)
        compose.onNodeWithTag("workshop_empty_cut").performClick()
        assertEquals(1, cuts)
    }

    @Test
    fun aFilterThatFindsNothingSaysSoAndShowsAllAgain() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val voice = board.store.pieces("a")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, emptyList(), onClose = {}) } }
        compose.onNodeWithTag("workshop_filter_drums").performClick()
        compose.onNodeWithTag("workshop_filter_empty").assertTextContains("Aucun bout", substring = true)
        compose.onNodeWithTag("workshop_show_all").performClick()
        voice.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
    }
}
