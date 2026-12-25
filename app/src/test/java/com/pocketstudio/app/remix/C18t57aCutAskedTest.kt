package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.remix.WorkshopTestKit.FRAMES
import com.pocketstudio.model.Remix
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

    private fun open() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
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
}
