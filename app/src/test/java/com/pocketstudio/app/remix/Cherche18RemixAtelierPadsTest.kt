package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.LiveClip
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red test, nothing repaired): « Le premier pad libre » of the workshop when no pad is free. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixAtelierPadsTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun theFirstFreePadWithNoneFreeAnswersInTheWorkshop() {
        val store = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf")).store
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        var full = WorkshopTestKit.project("a")
        repeat(16) { full = full.copy(live = full.live.with(it, LiveClip("pad$it.wav", "Son $it"))) }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val host = WorkshopTestKit.RouterHost(full, store)
        val board = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        assertEquals("the 16 live pads are taken", 0, board.livePads().count { it == null })
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        // The whole Remix page, as the user has it: the workshop is opened from the song's card.
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, sets), RemixActions(board = board)) } }
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_tile_${store.pieces("a").first().id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_pads").performClick()
        val first = compose.onNodeWithTag("workshop_pad_first").performScrollTo()
        // Greyed out when no pad is free: a good answer too.
        val offered = SemanticsProperties.Disabled !in first.fetchSemanticsNode().config
        if (offered) first.performClick()
        compose.waitForIdle()
        val said = board.state.value.message
        val asked = listOf("pad_pick", "workshop_pad_busy").any { compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() }
        scope.cancel()
        assertTrue("nothing is put", host.livePuts.isEmpty())
        assertTrue(
            "« Le premier pad libre » does nothing: no word, and the question waits unseen (${board.state.value.pick != null})",
            !offered || asked || !said.isNullOrBlank(),
        )
    }
}
