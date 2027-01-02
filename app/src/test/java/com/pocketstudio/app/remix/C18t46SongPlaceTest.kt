package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-46, V1-147: « Je touche « Dans le morceau » : l'appli me demande où poser le bout avant de le placer. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46SongPlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private class Song : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        val sent = mutableListOf<StemDestination>()
        override fun songParts() = listOf("Intro" to 0, "Refrain" to 64)
        override fun send(sel: StemSelection, dest: StemDestination) { sent += dest }
        override fun sendPieces(sels: List<StemSelection>, dest: StemDestination) { sent += dest }
    }

    private val song = Song()

    private fun asked(button: String) {
        compose.onNodeWithTag(button).performClick()
        compose.waitForIdle()
        assertTrue("placed without asking: ${song.sent}", song.sent.isEmpty())
        compose.onNodeWithTag("song_place_cancel").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("song_place").assertCountEquals(0)
        assertTrue("« Annuler » placed it: ${song.sent}", song.sent.isEmpty())
        compose.onNodeWithTag(button).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("song_place_part_1").performClick()
        compose.waitForIdle()
        assertEquals(listOf<StemDestination>(StemDestination.Track(atStep = 64)), song.sent)
        compose.onAllNodesWithTag("song_place").assertCountEquals(0)
    }

    @Test
    fun theCutAsksWhereInTheSong() {
        val model = CutTestKit.model(CutTestKit.cuts(4))
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), song, onClose = {}, model = model) } }
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.waitForIdle()
        asked("cut_to_track")
    }

    @Test
    fun theBoardAsksWhereInTheSong() {
        val view = StemBoardView(BoardTestKit.FRAMES)
        compose.setContent { PocketStudioTheme { StemBoard(BoardTestKit.ui(), song, onClose = {}, view = view, onCut = {}) } }
        compose.runOnIdle { view.select(3, 4 * 48_000L, 12 * 48_000L) }
        compose.onNodeWithTag("board_to_track").performScrollTo()
        asked("board_to_track")
    }

    @Test
    fun itsOwnPlaceIsOffered() {
        val model = CutTestKit.model(CutTestKit.cuts(4))
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), song, onClose = {}, model = model) } }
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_to_track").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("song_place_own").performClick()
        compose.waitForIdle()
        assertEquals(listOf<StemDestination>(StemDestination.Track()), song.sent)
    }
}
