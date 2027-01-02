package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.remix.MyPiecesHost
import com.pocketstudio.app.remix.StemDestination
import com.pocketstudio.app.remix.WorkshopTestKit
import com.pocketstudio.app.ui.StructureSwitch
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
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

/**
 * Remix audit 1215, X3: « En Simple (Mon morceau) comme en Pro (Structure), un bouton « Mes bouts », toujours au même
 * endroit, ouvre l'atelier en demi-feuille ; je glisse sans quitter l'écran. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h740dp-xxhdpi")
class MyPiecesHalfSheetTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private lateinit var board: WorkshopTestKit.ShelfBoard
    private var pro by mutableStateOf(false)
    private var p = project(2)

    private fun project(parts: Int) = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
        .let { it.copy(song = List(parts) { i -> SongPart(i % 2, 1) }).sanitized() }

    private fun open(pieces: Int = 2, parts: Int = 2) {
        p = project(parts)
        board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        if (pieces > 0) WorkshopTestKit.seed(board.store, "a", "Chanson A", pieces)
        board.parts = listOf("Intro" to 0, "Refrain" to 64)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme {
                MyPiecesHost(board, listOf(set), onGo = {}) {
                    if (pro) {
                        TimelineScreen(
                            TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue))), TimelineActions(), barDp = 40.dp,
                            embedded = true, lead = { StructureSwitch(parts = false) {} }, expand = {},
                        )
                    } else {
                        SessionScreen(
                            SessionScreenUi(scenes = p.scenes, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0),
                            SessionActions(), simple = true,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun bounds(tag: String): Rect {
        val n = compose.onNode(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNode()
        return Rect(n.positionInRoot, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))
    }

    @Test
    fun theButtonIsInTheSameCornerInSimpleAndInPro() {
        open()
        compose.onNodeWithTag("session").assertExists()
        compose.onNodeWithTag("my_pieces").assertIsDisplayed()
        val simple = bounds("my_pieces")
        pro = true
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_screen").assertExists()
        compose.onNodeWithTag("my_pieces").assertIsDisplayed()
        assertEquals("« Mes bouts » stays put from Simple to Pro", simple, bounds("my_pieces"))
        val root = compose.onRoot().fetchSemanticsNode().size
        assertTrue("in the lower corner of the song ($simple in $root)", simple.center.y > root.height * 0.6f && simple.center.x > root.width * 0.5f)
    }

    @Test
    fun aTouchOpensTheWorkshopInAHalfSheetTheSongStaysInSight() {
        open()
        compose.onNodeWithTag("my_pieces").performClick()
        compose.onNodeWithTag("my_pieces_sheet").assertIsDisplayed()
        compose.onNodeWithTag("workshop").assertExists()
        val root = compose.onRoot().fetchSemanticsNode().size
        val sheet = bounds("my_pieces_sheet")
        assertTrue("a half sheet, at the bottom ($sheet in $root)", sheet.top >= root.height * 0.25f && sheet.bottom >= root.height - 1f)
        assertTrue("tall enough to work in ($sheet in $root)", sheet.height >= root.height * 0.5f)
        // The song is still the screen: its top is under the veil, in sight.
        compose.onNodeWithTag("session").assertIsDisplayed()
        // A touch on the veil puts the sheet away.
        compose.onNodeWithTag("my_pieces_scrim").performTouchInput { click(Offset(width / 2f, 40f)) }
        compose.onNodeWithTag("my_pieces_sheet").assertDoesNotExist()
        compose.onNodeWithTag("my_pieces").assertIsDisplayed()
    }

    @Test
    fun aPieceDraggedOnAPartOfTheSongIsPutThereWithoutLeavingTheSong() {
        open()
        pro = true
        compose.waitForIdle()
        compose.onNodeWithTag("my_pieces").performClick()
        val tile = "workshop_tile_${board.store.pieces("a").first().id}"
        compose.onNodeWithTag(tile).performScrollTo()
        fun centre(tag: String) = bounds(tag).center
        compose.onNodeWithTag(tile).performTouchInput { down(center); advanceEventTime(800); moveBy(Offset(0f, 2f)) }
        compose.onNodeWithTag("workshop_to_track").performScrollTo()
        val toTrack = centre("workshop_to_track") - centre(tile)
        compose.onNodeWithTag(tile).performTouchInput { moveTo(center + toTrack) }
        // Held there: the spring opens the parts (a frame must see the finger first).
        compose.onNodeWithTag(tile).performTouchInput { advanceEventTime(1_000); moveBy(Offset(1f, 0f)) }
        val toPart = centre("workshop_part_1") - centre(tile)
        compose.onNodeWithTag(tile).performTouchInput { moveTo(center + toPart); up() }
        assertEquals(StemDestination.Track(atStep = 64), board.sent.single().second)
        compose.onNodeWithTag("timeline_screen").assertExists()
    }

    @Test
    fun theButtonCoversNothingTheZoomAndTheEndOfTheSongStayInReach() {
        open(parts = 14)
        // Simple: scrolled to its end, the song's last button clears « Mes bouts ».
        repeat(6) { compose.onNodeWithTag("session").performTouchInput { swipeUp() } }
        compose.waitForIdle()
        val last = bounds("song_what_plays")
        val button = bounds("my_pieces")
        assertTrue("the end of the song scrolls clear of the button ($last / $button)", last.bottom <= button.top)
        // Pro: the timeline's zoom floats in the same corner; it rises above the button.
        pro = true
        compose.waitForIdle()
        val zoom = bounds("timeline_zoom_out")
        assertTrue("the zoom is not under the button (${zoom} / ${bounds("my_pieces")})", !zoom.overlaps(bounds("my_pieces")))
    }

    @Test
    fun noPieceYetNoButton() {
        open(pieces = 0)
        compose.onNodeWithTag("session").assertExists()
        compose.onNodeWithTag("my_pieces").assertDoesNotExist()
    }

    @Test
    fun screenshots() {
        open(pieces = 4)
        compose.onRoot().captureRoboImage("screenshots/remix/x3_my_pieces_simple.png")
        compose.onNodeWithTag("my_pieces").performClick()
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/remix/x3_my_pieces_sheet.png")
        compose.onNodeWithTag("my_pieces_scrim").performTouchInput { click(Offset(width / 2f, 40f)) }
        pro = true
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/remix/x3_my_pieces_pro.png")
    }
}
