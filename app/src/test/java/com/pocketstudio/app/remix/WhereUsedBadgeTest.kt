package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PieceUse
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Remix audit 1215, W9: « Chaque vignette dit où le bout sert : « Pad 5 », « Live », « Refrain ». »
 * A piece put somewhere looked the same as one never used: the shelf did not know.
 * Since C18T-55 (V1-213: « Je lis un message sur un pad : il précise « pad du Live » ou « pad de Batterie ». ») the
 * badge says « Pad A5 du Live »: a cut piece always goes on a pad of the Live.
 */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class WhereUsedBadgeTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    private val pad5 = PieceUse(PieceUse.PAD, pad = 4)
    private val refrain = PieceUse(PieceUse.TRACK, part = "Refrain")
    private val live = PieceUse(PieceUse.LIVE)

    @Test
    fun eachPutIsKeptOnThePieceTheLastThreeTheLatestLast() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        // Another song's project: « Dans le Live » goes on a live pad, not in the remix column.
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz"), store)
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        r.send(sel, StemDestination.LivePad(4))
        r.send(sel, StemDestination.Track(atStep = 64))
        r.send(sel, StemDestination.Live)
        assertEquals(listOf(pad5, refrain, live), store.pieces("a").first().uses)
        assertEquals(Landing(sel, Landing.Kind.LIVE), r.state.value.landed)
        // Put again where it already was: moved to the end, not twice.
        r.send(sel, StemDestination.LivePad(4))
        assertEquals(listOf(refrain, live, pad5), store.pieces("a").first().uses)
        // A fourth place: the oldest is forgotten.
        r.send(sel, StemDestination.Track(atStep = 0))
        assertEquals(listOf(live, pad5, PieceUse(PieceUse.TRACK, part = "Intro")), store.pieces("a").first().uses)
        assertEquals(3, com.pocketstudio.model.CutShelf.USES)
        // The other piece was put nowhere.
        assertEquals(emptyList<PieceUse>(), store.pieces("a")[1].uses)
    }

    @Test
    fun theUsesSurviveARecutAndACopyStartsWithNone() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        store.use("a", piece.stem, piece.start, piece.end, pad5)
        WorkshopTestKit.seed(store, "a", "Chanson A", 3)
        assertEquals(listOf(pad5), store.pieces("a").first { it.id == piece.id }.uses)
        val copy = store.duplicate("a", piece.id)!!
        assertEquals(emptyList<PieceUse>(), store.pieces("a").first { it.id == copy }.uses)
        assertEquals(listOf(pad5), store.pieces("a").first { it.id == piece.id }.uses)
        store.unuse("a", piece.stem, piece.start, piece.end, pad5)
        assertEquals(emptyList<PieceUse>(), store.pieces("a").first { it.id == piece.id }.uses)
    }

    @Test
    fun eachTileSaysWhereItsPieceServesTheLatestFirst() {
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val (first, second, third) = board.store.pieces("a")
        listOf(pad5, refrain, live).forEach { board.store.use("a", first.stem, first.start, first.end, it) }
        board.store.use("a", second.stem, second.start, second.end, PieceUse(PieceUse.TRACK))
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        compose.onNodeWithTag("workshop_badge_${first.id}", useUnmergedTree = true).performScrollTo().assertTextEquals("Live · Refrain · Pad A5 du Live")
        // A track put with no song made: « Morceau ».
        compose.onNodeWithTag("workshop_badge_${second.id}", useUnmergedTree = true).performScrollTo().assertTextEquals("Morceau")
        compose.onNodeWithTag("workshop_badge_${third.id}", useUnmergedTree = true).assertDoesNotExist()
    }
}
