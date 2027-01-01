package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-49: « Tableau des pistes »: the page slides from the ruler, a gesture taken away changes nothing, a message hides no action. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class P49BoardTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private val beat = 24_000L
    private val view = StemBoardView(BoardTestKit.FRAMES)

    private fun show(height: Int, actions: StemBoardActions = BoardTestKit.Actions(), width: Int = 411, scale: Float = 1f, setId: String = "song", onDrums: (() -> Unit)? = null) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(width.dp, height.dp).testTag("frame")) {
                        StemBoard(BoardTestKit.ui(setId), actions, onClose = {}, view = view, onCut = {}, onDrums = onDrums)
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun choose(from: Int, to: Int) {
        compose.runOnIdle { view.select(3, from * beat, to * beat) }
        compose.waitForIdle()
    }

    private fun chosen() = Triple(view.selStem, view.selStart / beat, view.selEnd / beat)

    /** The node that scrolls the page holding [tag]. */
    private fun page(tag: String): SemanticsNode {
        var n: SemanticsNode? = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        while (n != null) {
            if (n.config.getOrElseNullable(SemanticsProperties.VerticalScrollAxisRange) { null } != null) return n
            n = n.parent
        }
        error("nothing scrolls around $tag")
    }

    private fun touch(tag: String, block: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag(tag).performTouchInput(block)
        compose.waitForIdle()
    }

    // --- S-42-6 ----------------------------------------------------------------------------------

    @Test
    fun slidingUpFromTheRulerMovesThePage() {
        show(BoardTestKit.PRO_GUIDE_HEIGHT_DP)
        choose(4, 40)
        touch("board_ruler") {
            down(center)
            repeat(4) { moveBy(Offset(0f, -30.dp.toPx())) }
            up()
        }
        val dp = page("board_ruler").config[SemanticsProperties.VerticalScrollAxisRange].value() / compose.density.density
        assertTrue("the page moved $dp dp for a finger that moved 120 dp", dp >= 60f)
        assertEquals(Triple(3, 4L, 40L), chosen())
    }

    // --- S-42-7 ----------------------------------------------------------------------------------

    @Test
    fun aStillFingerTakenAwayByThePhoneKeepsTheStretch() {
        show(640)
        choose(20, 70)
        touch("board_track_1") { down(center); cancel() }
        assertEquals("the stretch chosen (stem, first beat, end beat)", Triple(3, 20L, 70L), chosen())
    }

    @Test
    fun aSlideTakenAwayByThePhoneKeepsTheStretch() {
        show(640)
        choose(20, 70)
        touch("board_track_1") {
            down(center)
            repeat(4) { moveBy(Offset(30.dp.toPx(), 0f)) }
            cancel()
        }
        assertEquals(Triple(3, 20L, 70L), chosen())
    }

    @Test
    fun aHandleTakenAwayByThePhoneKeepsTheStretch() {
        show(640)
        choose(20, 70)
        touch("board_track_3") {
            down(Offset(view.x(70 * beat), centerY))
            repeat(4) { moveBy(Offset(-20.dp.toPx(), 0f)) }
            cancel()
        }
        assertEquals(Triple(3, 20L, 70L), chosen())
    }

    /** Nothing was chosen: nothing is after it either. */
    @Test
    fun aSlideTakenAwayWithNothingChosenChoosesNothing() {
        show(640)
        touch("board_track_1") {
            down(center)
            repeat(4) { moveBy(Offset(30.dp.toPx(), 0f)) }
            cancel()
        }
        assertEquals(null, compose.runOnIdle { view.selection("song") })
    }

    @Test
    fun controlAFingerLiftedStillWorks() {
        show(640)
        choose(20, 70)
        touch("board_track_1") {
            down(center)
            repeat(4) { moveBy(Offset(30.dp.toPx(), 0f)) }
            up()
        }
        assertEquals("the slide chose on its own track", 1, view.selStem)
        touch("board_track_2") { down(center); up() }
        assertEquals("a touch elsewhere lets go", null, compose.runOnIdle { view.selection("song") })
    }

    // --- S-42-8 ----------------------------------------------------------------------------------

    @Test
    fun aTrackMutedWhileTheBoardIsOpenSaysSo() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store)
        val set = host.p.remix.setId!!
        val router = StemBoardRouter(CoroutineScope(Dispatchers.Unconfined), host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        show(640, router, setId = set)
        val bass = 1
        fun said() = compose.onAllNodesWithTag("board_cut_$bass", useUnmergedTree = true).fetchSemanticsNodes().size
        assertEquals("nothing muted yet", 0, said())
        mute(host, bass, true)
        assertEquals("« coupée » is said", 1, said())
        mute(host, bass, false)
        assertEquals("and no longer once it sounds again", 0, said())
    }

    private fun mute(host: WorkshopTestKit.RouterHost, stem: Int, on: Boolean) {
        val r = host.p.remix
        val stems = List(maxOf(r.stems.size, 4)) { r.stems.getOrNull(it) ?: com.pocketstudio.model.StemMix() }
        host.p = host.p.copy(remix = r.copy(stems = stems.mapIndexed { i, s -> if (i == stem) s.copy(mute = on) else s }))
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    // --- S-46-5 ----------------------------------------------------------------------------------

    private val long = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain »."

    @Test fun everyActionIsReachableUnderAMessageInPro() = reachable(411, BoardTestKit.PRO_GUIDE_HEIGHT_DP, 1f)

    @Test fun everyActionIsReachableUnderAMessageInProLargeText() = reachable(360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, 1.3f)

    @Test fun everyActionIsReachableUnderAMessageOnAShortPage() = reachable(360, 400, 1f)

    @Test fun everyActionIsReachableUnderAMessageOnAShortPageLargestText() = reachable(360, 480, 2f)

    @Test fun everyActionIsReachableUnderAMessageOnATallPage() = reachable(411, 640, 1.3f)

    /** The page slid by hand from one end to the other: each action is whole, clear of the message, somewhere. */
    private fun reachable(width: Int, height: Int, scale: Float) {
        val actions = BoardTestKit.Actions()
        show(height, actions, width, scale)
        choose(4, 40)
        compose.runOnIdle { actions.state.value = StemBoardState(message = long, placed = 2) }
        compose.waitForIdle()
        val tags = listOf(
            "board_play", "board_fade_small", "board_fade_medium", "board_fade_none", "board_to_pad", "board_to_track", "board_to_live",
            "board_to_pad_pick", "board_to_instrument", "board_chop", "board_cut",
        ).filter { compose.onAllNodesWithTag(it, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        assertTrue("the card's actions are there: $tags", tags.size >= 9)
        val left = tags.toMutableSet()
        val range = page("board_to_pad").config[SemanticsProperties.VerticalScrollAxisRange]
        val frame = compose.onNodeWithTag("frame").wholeBox()
        val step = 16 * compose.density.density
        compose.runOnIdle { page("board_to_pad").config[SemanticsActions.ScrollBy].action!!(0f, -100_000f) }
        compose.waitForIdle()
        var last = -1f
        while (left.isNotEmpty()) {
            val answer = compose.onNodeWithTag("board_answer").wholeBox()
            val chip = compose.onAllNodesWithTag("scroll_hint", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot ?: Rect.Zero
            left.removeAll { tag ->
                val b = compose.onNodeWithTag(tag, useUnmergedTree = true).wholeBox()
                b.top >= frame.top - 0.5f && b.bottom <= frame.bottom + 0.5f && !b.overlaps(answer) && !b.overlaps(chip)
            }
            if (range.value() == last) break
            last = range.value()
            compose.runOnIdle { page("board_to_pad").config[SemanticsActions.ScrollBy].action!!(0f, step) }
            compose.waitForIdle()
        }
        assertEquals("under the message wherever the page is slid, until « OK »", emptySet<String>(), left)
    }

    // --- S-49-2 ----------------------------------------------------------------------------------

    @Test
    fun aSoundPutOnADrumPadHasItsWayThere() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project(), store)
        val router = StemBoardRouter(CoroutineScope(Dispatchers.Unconfined), host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        var drums = 0
        show(640, router, setId = host.p.remix.setId!!, onDrums = { drums++ })
        compose.runOnIdle {
            view.select(3, 4 * beat, 12 * beat)
            router.send(StemSelection(host.p.remix.setId!!, 3, 4 * beat, 12 * beat), StemDestination.Pad(0))
        }
        compose.waitUntil(5_000) { compose.onAllNodesWithTag("board_message_see", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("board_message_see").performClick()
        compose.runOnIdle { assertEquals("« Voir » goes to the kit's pads", 1, drums) }
    }

    // --- S-planche-2 -----------------------------------------------------------------------------

    /** The message is longer than its room: an arrow says so, a touch brings the end, then it goes. */
    @Test
    fun aMessageLongerThanItsRoomSaysItGoesOn() {
        val actions = BoardTestKit.Actions()
        show(BoardTestKit.PRO_GUIDE_HEIGHT_DP, actions, 360, 2f)
        choose(4, 40)
        compose.runOnIdle { actions.state.value = StemBoardState(message = "$long $long") }
        compose.waitForIdle()
        val more = hasTestTag("board_message_more")
        assertEquals("an arrow in the message's card", 1, compose.onAllNodes(more and hasAnyAncestor(hasTestTag("board_answer")), useUnmergedTree = true).fetchSemanticsNodes().size)
        repeat(12) {
            if (compose.onAllNodes(more, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) {
                compose.onNode(more, useUnmergedTree = true).performClick()
                compose.waitForIdle()
            }
        }
        assertEquals("the end read, no arrow any more", 0, compose.onAllNodes(more, useUnmergedTree = true).fetchSemanticsNodes().size)
        val text = compose.onNodeWithTag("board_message", useUnmergedTree = true)
        assertEquals("the last line is in sight", text.wholeBox().bottom, text.fetchSemanticsNode().boundsInRoot.bottom, 2f)
    }

    @Test
    fun aShortMessageHasNoArrow() {
        val actions = BoardTestKit.Actions()
        show(640, actions)
        choose(4, 40)
        compose.runOnIdle { actions.state.value = StemBoardState(message = "Fait.") }
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithTag("board_message_more", useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
