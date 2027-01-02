package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.WorkshopTestKit.BAR
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot P-48, S-n6-5: « « Là où joue le morceau » pose le bout là où il joue quand je touche, et la question dit « les
 * poser » quand j'en ai coché plusieurs. » The project's own router is behind the question.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class P48SongPlaceTest {
    @get:Rule val compose = createComposeRule()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After fun tearDown() = scope.cancel()

    private class Host(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        var step = -1
        override fun songStepNow() = step
    }

    private fun piece(i: Int) = StemSelection("a", VOCALS_STEM, i * 2 * BAR, (i + 1) * 2 * BAR)

    private fun ask(host: Host, sels: List<StemSelection>): () -> StemDestination.Track? {
        val board = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val open = mutableStateOf(true)
        var picked: StemDestination.Track? = null
        compose.setContent {
            PocketStudioTheme {
                if (open.value) SongPlaceDialog(board, sels, onPick = { picked = it; open.value = false; board.sendPieces(sels, it) }, onDismiss = { open.value = false })
            }
        }
        compose.waitForIdle()
        return { picked }
    }

    @Test
    fun whereTheSongPlaysIsReadAtTheTouch() {
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a")))
        host.step = 16
        ask(host, listOf(piece(0)))
        // The song went on while the question was read.
        host.step = 64
        compose.onNodeWithTag("song_place_here").performClick()
        compose.waitForIdle()
        assertEquals("the piece lands where the song was when the question opened", listOf(64), host.real.steps)
    }

    @Test
    fun theSongStoppedSinceKeepsThePlaceOffered() {
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("a")))
        host.step = 16
        ask(host, listOf(piece(0)))
        host.step = -1
        compose.onNodeWithTag("song_place_here").performClick()
        compose.waitForIdle()
        assertEquals(listOf(16), host.real.steps)
    }

    /** With no part to choose, the question speaks of the pieces ticked. */
    @Test
    fun severalPiecesAreAskedForInThePlural() {
        val bare = WorkshopTestKit.project("a").copy(song = emptyList())
        ask(Host(WorkshopTestKit.RouterHost(bare)), listOf(piece(0), piece(1)))
        compose.onNodeWithText("Où les poser ?").assertIsDisplayed()
    }

    @Test
    fun onePieceIsAskedForInTheSingular() {
        val bare = WorkshopTestKit.project("a").copy(song = emptyList())
        ask(Host(WorkshopTestKit.RouterHost(bare)), listOf(piece(0)))
        compose.onNodeWithText("Où le poser ?").assertIsDisplayed()
    }
}
