package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.help.ScreenHelp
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

/** Lot T18-15, the workshop: V2-124 (whose song a piece serves in), V2-008 (the pads in sight), V2-048 (hold to carry). */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1815WorkshopTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    // --- V2-124 -----------------------------------------------------------------------------------

    @Test
    fun aPiecePutInAnotherSongSaysThatSongsName() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz").copy(name = "Matin"), store)
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        router.send(sel, StemDestination.LivePad(4))
        router.send(sel, StemDestination.Track(atStep = 64))
        // Another song is opened: the piece serves there too.
        host.p = WorkshopTestKit.project("zz").copy(name = "Soir")
        router.send(sel, StemDestination.LivePad(1))
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(router, listOf(set), onClose = {}) } }
        // The open song needs no name; the others say theirs.
        compose.onNodeWithTag("workshop_badge_${piece.id}", useUnmergedTree = true).performScrollTo()
            .assertTextEquals("Pad A2 du Live · Refrain (Matin) · Pad A5 du Live (Matin)")
    }

    /** The app gives the workshop the board behind [beforePlay]. */
    @Test
    fun insideTheAppAPiecePutInAnotherSongSaysItsNameToo() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz").copy(name = "Matin"), store)
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        router.send(sel, StemDestination.LivePad(4))
        router.send(sel, StemDestination.Track(atStep = 64))
        // Another song is opened: the piece serves there too.
        host.p = WorkshopTestKit.project("zz").copy(name = "Soir")
        router.send(sel, StemDestination.LivePad(1))
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(router.beforePlay {}, listOf(set), onClose = {}) } }
        // The open song needs no name; the others say theirs.
        compose.onNodeWithTag("workshop_badge_${piece.id}", useUnmergedTree = true).performScrollTo()
            .assertTextEquals("Pad A2 du Live · Refrain (Matin) · Pad A5 du Live (Matin)")
    }

    // --- V2-008 -----------------------------------------------------------------------------------

    /** Where [tag] is laid out, whole: not clipped by what scrolls over it. */
    private fun whole(tag: String): Pair<Float, Float> =
        compose.onNodeWithTag(tag).fetchSemanticsNode().let { it.positionInRoot.y to it.positionInRoot.y + it.size.height }

    private fun padsInSight(half: Boolean, height: Int, font: Float) {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 4)
        board.pads = List(16) { if (it < 3) "Son ${it + 1}" else null }
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
                PocketStudioTheme { Box(Modifier.fillMaxWidth().height(height.dp)) { WorkshopScreen(board, listOf(set), onClose = {}, half = half) } }
            }
        }
        val piece = board.store.pieces("a").first()
        compose.onNodeWithTag("workshop_tile_${piece.id}").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_pads").performClick()
        compose.waitForIdle()
        val dock = compose.onNodeWithTag("workshop_dock").fetchSemanticsNode().parent!!.boundsInRoot.let { whole ->
            // The screen the dock may take: from its own visible top to the page's foot.
            val seen = compose.onNodeWithTag("workshop_dock").fetchSemanticsNode().boundsInRoot
            seen.top to minOf(whole.bottom, height * compose.density.density)
        }
        val out = (0 until 16).filter { i -> whole("workshop_pad_$i").let { (top, bottom) -> top < dock.first - 0.5f || bottom > dock.second + 0.5f } }
        assertEquals("pads not whole in the dock (font $font, $height dp)", emptyList<Int>(), out)
    }

    @Test fun thePadsToChooseAreWholeOnTheReferencePhone() = padsInSight(half = false, height = 780, font = 1f)

    @Test fun thePadsToChooseAreWholeOnAShortPhone() = padsInSight(half = false, height = 560, font = 1f)

    @Test fun thePadsToChooseAreWholeInTheHalfSheet() = padsInSight(half = true, height = 560, font = 1f)

    @Test fun thePadsToChooseAreWholeInVeryLargeType() = padsInSight(half = false, height = 780, font = 2f)

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun thePadsToChooseAreWholeSideways() = padsInSight(half = false, height = 330, font = 1f)

    // --- V2-048 -----------------------------------------------------------------------------------

    @Test
    fun aHeldPieceLiftsBeforeTheFingerMovesAndTheHelpSaysItCanBeCarried() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { WorkshopScreen(board, listOf(set), onClose = {}) } } }
        val hint = compose.onNodeWithTag("workshop_dock_hint", useUnmergedTree = true).fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }
        val tile = "workshop_tile_${board.store.pieces("a").first().id}"
        compose.onNodeWithTag(tile).performScrollTo().performTouchInput { down(center + Offset(1f, 0f)) }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithTag("workshop_lifted").assertExists()
        compose.onNodeWithTag(tile).performTouchInput { up() }
        val asked = "reste appuyé"
        assertTrue("the workshop's own line: $hint", asked in hint)
        assertTrue("the help of « Mettre les bouts sur… »: ${ScreenHelp.CUT_SEND.text}", asked in ScreenHelp.CUT_SEND.text)
        assertTrue("and it can be slid: ${ScreenHelp.CUT_SEND.text}", "glisse" in ScreenHelp.CUT_SEND.text)
    }
}
