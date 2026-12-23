package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-remix-35: a copy recoloured gives its own colour to the pad. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t03EnvoisSuiteTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The workshop's own way (touch the copy, « Sur un pad », a pad), its sends handed to the app's real router. */
    @Test
    fun aCopyRecolouredGivesItsOwnColourToThePad() {
        val shelf = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(shelf.store, "a", "Chanson A", 1)
        val first = shelf.store.pieces("a").first()
        val copy = shelf.store.duplicate("a", first.id)!!
        shelf.store.recolor("a", first.id, 5)
        shelf.store.recolor("a", copy, 3)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), shelf.store)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val board = object : StemBoardActions by shelf {
            override fun send(sel: StemSelection, dest: StemDestination) = router.send(sel, dest)
        }
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        listOf(copy to 0, first.id to 1).forEach { (piece, pad) ->
            compose.onNodeWithTag("workshop_tile_$piece").performScrollTo().performClick()
            compose.onNodeWithTag("workshop_to_pads").performScrollTo().performClick()
            compose.onNodeWithTag("workshop_pad_$pad").performScrollTo().performClick()
            compose.waitForIdle()
        }
        scope.cancel()
        assertEquals("each pad wears the colour of the piece put on it", listOf("pad" to 3, "pad" to 5), host.colors)
    }
}
