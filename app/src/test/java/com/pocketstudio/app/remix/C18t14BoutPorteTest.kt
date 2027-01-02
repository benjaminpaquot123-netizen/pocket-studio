package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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

/** Lot C18T-14, from the hunt CHERCHE-18: the workshop's lifted piece, its half sheet over the song and the phone turned. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t14BoutPorteTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard
    private lateinit var set: StemSet

    private fun seed() {
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        board.parts = listOf("Intro" to 0, "Refrain" to 64)
        set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
    }

    private fun tile() = "workshop_tile_${board.store.pieces("a").first().id}"

    private fun centre(tag: String): Offset {
        val n = compose.onNodeWithTag(tag).fetchSemanticsNode()
        return n.positionInRoot + Offset(n.size.width / 2f, n.size.height / 2f)
    }

    /** What of [tag] is really in sight: clipped by the panels that scroll. */
    private fun seen(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun lift(tile: String) = compose.onNodeWithTag(tile).performTouchInput { down(center); advanceEventTime(800); moveBy(Offset(0f, 2f)) }

    private fun fingerTo(tile: String, at: Offset) {
        val by = at - centre(tile)
        compose.onNodeWithTag(tile).performTouchInput { moveTo(center + by) }
        compose.waitForIdle()
    }

    private fun gap(direction: LayoutDirection): Float {
        seed()
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        }
        compose.onNodeWithTag(tile()).performScrollTo()
        lift(tile())
        val finger = centre("workshop_to_live")
        fingerTo(tile(), finger)
        return kotlin.math.abs(centre("workshop_lifted").x - finger.x) / compose.density.density
    }

    @Test
    fun inArabicTheLiftedPieceFollowsTheFinger() {
        val gap = gap(LayoutDirection.Rtl)
        assertTrue("the lifted piece is $gap dp away from the finger", gap < 24f)
    }

    @Test
    fun inFrenchTheLiftedPieceFollowsTheFinger() {
        val gap = gap(LayoutDirection.Ltr)
        assertTrue("the lifted piece is $gap dp away from the finger", gap < 24f)
    }

    /** Holds a piece over « Sur un pad », then goes to pad [pad]; out of sight, waits at the panel's foot for it to come. */
    private fun carryToPad(pad: Int) {
        lift(tile())
        fingerTo(tile(), seen("workshop_to_pads").center)
        compose.onNodeWithTag(tile()).performTouchInput { advanceEventTime(1_000); moveBy(Offset(1f, 0f)) }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val tag = "workshop_pad_$pad"
        compose.onNodeWithTag(tag).assertExists()
        if (seen(tag).height <= 1f) {
            val dock = seen("workshop_dock")
            fingerTo(tile(), Offset(dock.center.x, dock.bottom - 4f))
            repeat(6) {
                compose.onNodeWithTag(tile()).performTouchInput { advanceEventTime(500); moveBy(Offset(if (it % 2 == 0) 1f else -1f, 0f)) }
                compose.mainClock.advanceTimeBy(500)
            }
            compose.waitForIdle()
        }
        val hidden = (0..15).filter { seen("workshop_pad_$it").height <= 1f }.map { it + 1 }
        assertTrue("pads out of the finger's reach: $hidden", seen(tag).height > 1f)
        fingerTo(tile(), seen(tag).center)
        compose.onNodeWithTag(tile()).performTouchInput { up() }
        assertEquals(StemDestination.LivePad(pad), board.sent.single().second)
    }

    private fun openHalf() {
        seed()
        compose.setContent { PocketStudioTheme { MyPiecesHost(board, listOf(set), onGo = {}) { Box(Modifier.fillMaxSize()) } } }
        compose.onNodeWithTag("my_pieces").performClick()
        compose.onNodeWithTag(tile()).performScrollTo()
    }

    @Test
    fun overTheSongAPieceCarriedByTheFingerReachesTheLastPads() {
        openHalf()
        carryToPad(12)
    }

    @Test
    fun overTheSongAPieceCarriedByTheFingerReachesTheFirstPads() {
        openHalf()
        carryToPad(0)
    }

    @Test
    fun onItsWholePageAPieceCarriedByTheFingerReachesTheLastPads() {
        seed()
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, listOf(set), onClose = {}) } }
        compose.onNodeWithTag(tile()).performScrollTo()
        carryToPad(12)
    }

    private fun typeAName(): String {
        openHalf()
        val piece = board.store.pieces("a").first().id
        compose.onNodeWithTag("workshop_more_$piece").performScrollTo().performClick()
        compose.onNodeWithTag("piece_sheet_name").performTextReplacement("Couplet")
        return piece
    }

    @Test
    fun aNameTypedIsKeptWhenTheSongAboveIsTouched() {
        val piece = typeAName()
        compose.onNodeWithTag("my_pieces_scrim").performTouchInput { click(Offset(width / 2f, 40f)) }
        compose.onNodeWithTag("my_pieces_sheet").assertDoesNotExist()
        assertEquals("Couplet", board.store.pieces("a").first { it.id == piece }.name)
    }

    @Test
    fun aNameTypedIsKeptWhenTheVeilOfTheSheetIsTouched() {
        val piece = typeAName()
        compose.onNodeWithTag("piece_sheet_veil").performTouchInput { click(Offset(width / 2f, 20f)) }
        compose.onNodeWithTag("piece_sheet").assertDoesNotExist()
        assertEquals("Couplet", board.store.pieces("a").first { it.id == piece }.name)
    }

    private var size by mutableStateOf(DpSize(400.dp, 800.dp))

    private fun turnWithThePadsOpen(to: DpSize) {
        seed()
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { Box(Modifier.requiredSize(size)) { WorkshopScreen(board, listOf(set), onClose = {}) } } }
        }
        compose.onNodeWithTag(tile()).performScrollTo().performClick()
        compose.onNodeWithTag("workshop_to_pads").performScrollTo().performClick()
        compose.onNodeWithTag("workshop_pad_0").assertExists()
        size = to
        compose.waitForIdle()
        compose.onNodeWithTag("workshop_dock").assertExists()
    }

    @Test
    fun thePadsOpenStayOpenWhenThePhoneIsTurned() {
        turnWithThePadsOpen(DpSize(800.dp, 380.dp))
        compose.onNodeWithTag("workshop_pad_0").assertExists()
    }

    @Test
    fun thePadsOpenStayOpenWhenTheScreenOnlyGetsShorter() {
        turnWithThePadsOpen(DpSize(400.dp, 600.dp))
        compose.onNodeWithTag("workshop_pad_0").assertExists()
    }
}
