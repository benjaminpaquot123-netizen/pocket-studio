package com.pocketstudio.app.remix

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T17-103: « Je lis le numéro de chaque bout (« Voix · Phrase 3 ») et il garde ce nom une fois posé ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepT17RemixNamesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The kit's host, with the names of what lands on a track, an instrument or a drum pad. */
    private class Named(val base: WorkshopTestKit.RouterHost) : StemBoardHost by base {
        val names = mutableListOf<String>()
        override suspend fun putOnPads(cuts: List<PadCut>) { names += cuts.map { it.name } }
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? { names += name; return 1 }
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double, color: Int): Int? { names += name; return 2 }
    }

    private fun store() = CutShelfStore(tmp.newFolder()).also { WorkshopTestKit.seed(it, "a", "Chanson A", 4) }

    private fun router(host: StemBoardHost) =
        StemBoardRouter(CoroutineScope(SupervisorJob() + Dispatchers.Unconfined), host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())

    private fun phrase(n: Int) = StemSelection("a", VOCALS_STEM, (n - 1) * 2 * WorkshopTestKit.BAR, n * 2 * WorkshopTestKit.BAR)

    @Test
    fun aPieceKeepsItsNameWhereverItIsPut() {
        val host = Named(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store()))
        val r = router(host)
        r.send(phrase(3), StemDestination.LivePad(4))
        assertEquals("Voix · Phrase 3", host.project().live.at(4)?.name)
        assertTrue(r.state.value.message!!, "« Voix · Phrase 3 »" in r.state.value.message!!)
        r.send(phrase(2), StemDestination.Track())
        r.send(phrase(1), StemDestination.Instrument)
        r.send(phrase(4), StemDestination.Pad(8))
        assertEquals(listOf("Voix · Phrase 2", "Voix · Phrase 1", "Voix · Phrase 4"), host.names)
        r.send(phrase(3), StemDestination.Live)
        assertEquals("Voix · Phrase 3", host.project().remix.cells.single().name)
    }

    /** The same piece put twice: two names, so that one pad is never taken for the other. */
    @Test
    fun aSecondCopyIsToldFromTheFirst() {
        val host = Named(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store()))
        val r = router(host)
        r.send(phrase(3), StemDestination.LivePad(4))
        r.send(phrase(3), StemDestination.LivePad(5))
        assertEquals("Voix · Phrase 3 2", host.project().live.at(5)?.name)
    }

    /** A stretch that is no piece of the workshop keeps the stem's name and a number. */
    @Test
    fun aStretchOfTheBoardKeepsItsPlainName() {
        val host = Named(WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store()))
        router(host).send(StemSelection("a", VOCALS_STEM, 0, WorkshopTestKit.BAR), StemDestination.LivePad(0))
        assertEquals("Voix 1", host.project().live.at(0)?.name)
    }

    @Test
    fun theNumberIsReadOnEachTile() = numbersAreRead(1f)

    @Test
    fun theNumberIsReadInBigLettersToo() = numbersAreRead(1.3f)

    private fun numbersAreRead(font: Float) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder())
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 12)
        val set = WorkshopTestKit.song(tmp.newFolder(), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
                    WorkshopScreen(board, listOf(set), onClose = {}, first = "a")
                }
            }
        }
        compose.onRoot().captureRoboImage("build/rep-t17-remix/tiles-$font.png")
        for (p in board.store.pieces("a")) {
            compose.onNodeWithTag("workshop_tile_${p.id}").performScrollTo()
            val names = compose.onAllNodes(hasAnyAncestor(hasTestTag("workshop_tile_${p.id}")), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
                ArrayList<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.firstOrNull()
            }.filter { it.layoutInput.text.text == p.name }
            assertTrue("« ${p.name} » is read on its tile", names.isNotEmpty())
            names.forEach { t ->
                assertFalse("« ${p.name} » is cut", t.hasVisualOverflow || (0 until t.lineCount).any { t.isLineEllipsized(it) })
            }
        }
    }
}
