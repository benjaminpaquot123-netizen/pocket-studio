package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W12: « Chaque chanson de l'atelier dit la place qu'elle prend ; « Supprimer la chanson et ses
 * bouts » demande d'abord, et rien n'est retiré de mes morceaux. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WorkshopDiskTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aSongSaysItsSizeAndGoesWithItsPiecesOnceConfirmed() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A", bytes = 3_000_000L))
        val deleted = mutableListOf<String>()
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}, onDeleteSong = { deleted += it }) } }
        compose.onNodeWithTag("workshop_song_size_a").assertTextContains("3 Mo", substring = true)
        compose.onNodeWithTag("workshop_song_delete_a").performScrollTo().performClick()
        compose.onNodeWithText("Rien ne sera retiré de tes morceaux", substring = true).assertExists()
        assertEquals(emptyList<String>(), deleted)
        compose.onNodeWithTag("workshop_delete_confirm").performClick()
        assertEquals(listOf("a"), deleted)
        assertNull(board.store.shelf.value.song("a"))
        compose.onNodeWithTag("workshop_song_a").assertDoesNotExist()
    }
}
