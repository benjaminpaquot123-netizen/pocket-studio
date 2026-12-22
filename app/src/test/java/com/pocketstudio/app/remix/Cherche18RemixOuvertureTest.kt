package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.rules.TemporaryFolder
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.coroutines.EmptyCoroutineContext

/**
 * CHERCHE-18, zone remix (red tests, nothing repaired): a cut asked for from elsewhere (the library, the bar's ↶)
 * while one of the Remix page's own screens is still open.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class Cherche18RemixOuvertureTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val frames = 60L * BOARD_RATE

    private class Actions : StemBoardActions by NoStemBoardActions {
        override val state = kotlinx.coroutines.flow.MutableStateFlow(StemBoardState())
    }

    private val peaks = StemPeakSource { _ -> StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }

    private fun ui(id: String, name: String) = StemBoardUi(id, name, frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)

    private fun set(id: String, name: String) = StemSet(File(tmp.root, id), name, 60.0, 1L, SongInfo(bpm = 120.0))

    @Test
    fun theLibrarysCutOpensThatSongEvenWithAnotherCutOpen() {
        val board = Actions()
        // The cut of « A » left open, then the library's « Découper « B » ».
        CutVisits.keepOpen(board, board = false, cut = true)
        val a = set("a", "Chanson A")
        val b = set("b", "Chanson B")
        var opened: String? = null
        val asked = mutableStateOf<String?>("b")
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, listOf(a, b), remix = Remix("a", "Chanson A", 120.0, 0.0), board = ui("a", "Chanson A")),
                    RemixActions(board = board, cutSong = { opened = it.id }),
                    cutAsked = asked.value,
                    cutAskHandled = { asked.value = null },
                )
            }
        }
        compose.waitForIdle()
        assertEquals("the page still shows the cut of the other song", "b", opened)
    }

    @Test
    fun backLeavesTheCutAfterTheBarsUndo() {
        val board = Actions()
        CutVisits.keepOpen(board, board = false, cut = true)
        // As AppRoot does after an undo that changed the cuts: the page drawn again, the song's cut asked for.
        val asked = mutableStateOf<String?>("song")
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, listOf(set("song", "Ma chanson")), remix = Remix("song", "Ma chanson", 120.0, 0.0), board = ui("song", "Ma chanson")),
                    RemixActions(board = board),
                    cutAsked = asked.value,
                    cutAskHandled = { asked.value = null },
                )
            }
        }
        compose.onNodeWithTag("cut_screen").assertExists()
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_screen").assertDoesNotExist()
    }
}
