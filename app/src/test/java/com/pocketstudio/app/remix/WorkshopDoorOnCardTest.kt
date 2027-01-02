package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W1: « Sous « Découper ce que je veux », une ligne « L'atelier · 12 bouts › » ouvre mes bouts. »
 * The pieces were kept on a shelf nobody could open.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopDoorOnCardTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun theCardsWorkshopLineSaysHowManyPiecesAndOpensThem() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set)), RemixActions(board = board)) }
        }
        compose.onNodeWithTag("workshop_door_a").performScrollTo().assertTextContains("L'atelier · 3 bouts", substring = true)
        compose.onNodeWithTag("workshop_door_a").performClick()
        compose.onNodeWithTag("workshop").assertExists()
        board.store.pieces("a").forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
        // « ← L'atelier »: back to the Remix page.
        compose.onNodeWithTag("workshop_back").performClick()
        compose.onNodeWithTag("workshop").assertDoesNotExist()
        compose.onNodeWithTag("stems_a").assertExists()
    }
}
