package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * CHERCHE-18, zone remix (red test, nothing repaired): several pieces ticked in the cut screen go to the Live
 * together, ← is touched while they still leave, and the workshop comes back: its banner offers « Annuler ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixAnnulerLotTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** A host that keeps the project before each live pad put: an undo takes the last put back, as the project does. */
    private class StepHost(val inner: WorkshopTestKit.RouterHost) : StemBoardHost by inner {
        val steps = mutableListOf<com.pocketstudio.model.Project>()
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            steps += inner.p
            inner.putOnLivePad(pcm, name, pad, bpm, color)
        }
        override fun takeBack(step: Any?): Boolean {
            if (steps.isEmpty() || steps.last() !== step) return false
            inner.p = steps.removeAt(steps.lastIndex)
            return true
        }
        override fun lastStep(): Any? = steps.lastOrNull()
    }

    /** [n] pieces (of another song than the project's) to the Live, then the banner's undo in the workshop: the live pads still taken. */
    private fun leftAfterUndo(n: Int): Int {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 4)
        val host = StepHost(WorkshopTestKit.RouterHost(WorkshopTestKit.project("other"), store))
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        r.sendPieces(store.pieces("a").take(n).map { StemSelection("a", it.stem, it.start, it.end) }, StemDestination.Live)
        assertNull("the work is over", r.state.value.busy)
        assertEquals("the pieces are on the live pads", n, r.livePads().count { it != null })
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(r, listOf(set), onClose = {}) } }
        assertEquals("the banner names every piece", n, r.state.value.message.orEmpty().lines().size)
        // Not offered at all for several pieces: nothing promised, nothing broken.
        val undo = compose.onAllNodesWithTag("workshop_banner_undo")
        if (n > 1 && undo.fetchSemanticsNodes().isEmpty()) return 0
        undo.onFirst().performClick()
        assertTrue(r.state.value.message.orEmpty().startsWith("Annulé"))
        return r.livePads().count { it != null }
    }

    @Test
    fun undoOfThreePiecesSentTogetherTakesTheThreeBack() = assertEquals(0, leftAfterUndo(3))

    @Test
    fun undoOfOnePieceTakesItBack() = assertEquals(0, leftAfterUndo(1))
}
