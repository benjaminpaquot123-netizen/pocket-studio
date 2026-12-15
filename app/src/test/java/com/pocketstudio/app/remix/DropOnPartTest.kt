package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W7: « « Dans le morceau », je choisis une partie (Intro, Refrain…) : le bout se pose à son début,
 * calé sur la mesure, au tempo du morceau. »
 * Replaces `Track(atStep = null)` from the workshop (where the song happened to be, or where the piece was in the
 * song): the user now says which part, and the piece starts with it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class DropOnPartTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun theSongsPartsAreOfferedAndThePieceGoesAtTheStartOfTheOneChosen() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        board.parts = listOf("Intro" to 0, "Refrain" to 64)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        val piece = board.store.pieces("a").first()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_track").performClick()
        compose.onNodeWithText("Dans quelle partie ?").assertExists()
        compose.onNodeWithTag("workshop_part_0").assertTextContains("Intro", substring = true)
        compose.onNodeWithTag("workshop_part_1").assertTextContains("Refrain", substring = true).performClick()
        assertEquals(StemSelection("a", piece.stem, piece.start, piece.end) to StemDestination.Track(atStep = 64), board.sent.single())
        // No song made yet: the start of the song.
        board.parts = emptyList()
        compose.onNodeWithTag("workshop_to_track").performClick()
        compose.onNodeWithTag("workshop_part_start").assertTextContains("Au début du morceau").performClick()
        assertEquals(StemDestination.Track(atStep = 0), board.sent.last().second)
    }

    @Test
    fun theRouterNamesThePartsAndSaysWhichOneThePieceStartsWith() {
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project())
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        assertEquals(listOf("Intro" to 0, "Refrain" to 64), r.songParts())
        val sel = StemSelection("a", 3, 96_000, 120_000)
        r.send(sel, StemDestination.Track(atStep = 64))
        assertEquals(64, host.steps.single())
        assertTrue(r.state.value.message!!, r.state.value.message!!.contains("au début de « Refrain »"))
        assertEquals(Landing(sel, Landing.Kind.TRACK, part = "Refrain"), r.state.value.landed)
    }
}
