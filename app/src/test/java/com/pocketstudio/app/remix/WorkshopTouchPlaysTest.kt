package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
 * Remix audit 1215, W3: « Dans l'atelier, mes bouts sont rangés par chanson, la dernière ouverte ; toucher un bout
 * le fait entendre. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopTouchPlaysTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun piecesAreBySongTheLatestOpenAndATouchPlaysThenStops() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        WorkshopTestKit.seed(board.store, "b", "Chanson B", 3)
        val root = tmp.newFolder("stems")
        val sets = listOf(WorkshopTestKit.song(root, "a", "Chanson A"), WorkshopTestKit.song(root, "b", "Chanson B"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        val a = board.store.pieces("a")
        val b = board.store.pieces("b")
        // The song cut last is open; the other one is folded, its count said.
        b.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
        a.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertDoesNotExist() }
        compose.onNodeWithTag("workshop_song_count_a").assertTextContains("2 bouts", substring = true)
        compose.onNodeWithTag("workshop_count").assertTextContains("5 bouts · 2 chansons", substring = true)
        // A touch plays the piece, a second one stops it.
        val piece = b.first()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        assertEquals(1, board.played.size)
        val sel = board.played.single()
        assertEquals("b", sel.setId)
        assertEquals(piece.stem, sel.stem)
        assertEquals(piece.start, sel.startFrame)
        assertEquals(piece.end, sel.endFrame)
        compose.onNodeWithTag("workshop_tile_${piece.id}").performClick()
        assertEquals(1, board.stops)
        // The folded song opens on a touch of its name.
        compose.onNodeWithTag("workshop_song_a").performScrollTo().performClick()
        a.forEach { compose.onNodeWithTag("workshop_tile_${it.id}").assertExists() }
    }
}
