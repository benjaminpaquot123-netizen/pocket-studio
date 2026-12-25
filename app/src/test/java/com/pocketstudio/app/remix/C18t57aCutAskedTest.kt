package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** V1-053: « Découper » asked from elsewhere, the old workshop still open: the song's cut opens, not the workshop. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18t57aCutAskedTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val peaks = StemPeakSource { _ -> StemPeaks.of(FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
    private val asked = mutableStateOf<String?>(null)
    private var handled = 0

    private fun shelf() = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf")).also { WorkshopTestKit.seed(it.store, "a", "Chanson A", 3) }

    private fun open(board: StemBoardActions = shelf()) {
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        val ui = StemBoardUi("a", "Chanson A", FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, listOf(set), remix = Remix("a", "Chanson A", 120.0, 0.0), board = ui),
                    RemixActions(board = board), cutAsked = asked.value, cutAskHandled = { handled++; asked.value = null },
                )
            }
        }
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun theCutAskedOpensOverTheOldWorkshop() {
        open()
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the workshop is open first", there("workshop"))
        asked.value = "a"
        compose.waitForIdle()
        assertTrue("the song's cut is open", there("cut_screen"))
        assertTrue("the old workshop is gone", !there("workshop"))
        assertEquals(1, handled)
    }

    @Test
    fun controlTheCutAskedOpensFromThePage() {
        open()
        asked.value = "a"
        compose.waitForIdle()
        assertTrue("the song's cut is open", there("cut_screen"))
        assertEquals(1, handled)
    }

    /** The cut left by its « Voir » for the workshop (V1-036), then a cut asked for over it: that way back is forgotten. */
    @Test
    fun theWorkshopOpenedLaterDoesNotGiveTheOldCutBack() {
        val shelf = shelf()
        val board = object : StemBoardActions by shelf {
            var kept: SongCuts = shelf.store.cutsOf("a")!!
            override fun savedCuts(setId: String, frames: Long) = kept
            override fun saveCuts(cuts: SongCuts) {
                kept = cuts
                shelf.store.sync(cuts, "Chanson A", FRAMES)
            }
        }
        CutVisits.keep(board, "a", AutoCut.Phrases, VOCALS_STEM)
        open(board)
        compose.onNodeWithTag("remix_cut_thumb").performClick()
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(width * 0.05f, height * 0.6f)) }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_shelved_see").performClick()
        compose.waitForIdle()
        assertTrue("the workshop is open over the cut", there("workshop"))
        asked.value = "a"
        compose.waitForIdle()
        assertTrue("the song's cut is open", there("cut_screen"))
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_back").performClick()
        compose.waitForIdle()
        assertTrue("« Retour » of the workshop gives a cut nobody left for it", !there("cut_screen"))
        assertTrue("the Remix page is back", there("remix_project"))
    }

    /** The cut of a library song is open; the project's own song is asked for: the board goes back to it, as AppRoot does. */
    @Test
    fun theProjectsSongAskedOverAnotherSongsCutOpens() {
        val sets = listOf("a" to "Chanson A", "b" to "Chanson B").map { (id, name) -> WorkshopTestKit.song(tmp.newFolder("stems-$id"), id, name) }
        val apart = mutableStateOf<String?>(null)
        val board = shelf()
        compose.setContent {
            PocketStudioTheme {
                val id = apart.value ?: "a"
                RemixScreen(
                    RemixUi(
                        true, SeparationState.Idle, sets, remix = Remix("a", "Chanson A", 120.0, 0.0),
                        board = StemBoardUi(id, sets.first { it.id == id }.name, FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext),
                    ),
                    RemixActions(board = board, cutSong = { if (it.id != "a") apart.value = it.id }, cutClosed = { apart.value = null }),
                    cutAsked = asked.value, cutAskHandled = { handled++; asked.value = null },
                )
            }
        }
        compose.waitForIdle()
        asked.value = "b"
        compose.waitForIdle()
        assertTrue("the library song's cut is open first", there("cut_screen") && apart.value == "b")
        asked.value = "a"
        compose.waitForIdle()
        assertEquals("the board is the project's song again", null, apart.value)
        assertTrue("the cut asked for never opened", there("cut_screen"))
    }
}
