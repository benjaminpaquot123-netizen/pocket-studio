package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-41: the grid scrolled with two fingers, wired as [LiveScreen] wires it (its ledger, then the view model). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t41LiveScrollTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var ledger: PressLedger
    private val key = SongPart.DRUMS

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    /** Three parts with drums, the grid playing part 1, nothing waiting. */
    private fun playing(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.duplicateScene()
        vm.toggleHit(1, 8)
        vm.selectScene(0)
        vm.togglePlay()
        assertNull(waiting(vm))
        ledger = PressLedger(undo = vm::retractLive)  // as the page's
    }

    private fun waiting(vm: RhythmViewModel): Int? = vm.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending

    private fun down(vm: RhythmViewModel, column: String?, scene: Int) =
        assertTrue("finger down on $scene", ledger.press("${column ?: "row"}:$scene", column) { vm.pressLive(column, scene) })

    private fun slid(vm: RhythmViewModel, column: String?, scene: Int) = ledger.retract("${column ?: "row"}:$scene", column) { vm.retractLive(column) }

    /** Witness: one finger, the scroll launches nothing. */
    @Test
    fun oneFingerScrollingLaunchesNothing() {
        val vm = playing()
        down(vm, key, 1)
        assertEquals(1, waiting(vm))
        slid(vm, key, 1)
        assertNull(waiting(vm))
    }

    /** Two fingers on one column, the last one slides first: nothing waits. */
    @Test
    fun twoFingersTheLastSlidingFirstLaunchesNothing() {
        val vm = playing()
        down(vm, key, 1)
        down(vm, key, 2)
        slid(vm, key, 2)
        slid(vm, key, 1)
        assertNull("cell waiting though both fingers scrolled", waiting(vm))
    }

    @Test
    fun twoFingersTheFirstSlidingFirstLaunchesNothing() {
        val vm = playing()
        down(vm, key, 1)
        down(vm, key, 2)
        slid(vm, key, 1)
        slid(vm, key, 2)
        assertNull("cell waiting though both fingers scrolled", waiting(vm))
    }

    /** The same on two rows' ▶. */
    @Test
    fun twoFingersOnTwoRowsLaunchNothing() {
        val vm = playing()
        down(vm, null, 1)
        down(vm, null, 2)
        slid(vm, null, 1)
        slid(vm, null, 2)
        assertNull("row waiting though both fingers scrolled", waiting(vm))
    }

    @Test
    fun twoFingersOnTwoRowsTheLastFirstLaunchNothing() {
        val vm = playing()
        down(vm, null, 1)
        down(vm, null, 2)
        slid(vm, null, 2)
        slid(vm, null, 1)
        assertNull("row waiting though both fingers scrolled", waiting(vm))
    }

    /** On the page itself: [scenes] of the drums column each under a finger, all the fingers sliding up the same way. */
    private fun scrolledOnThePage(vararg scenes: Int): Int? {
        val vm = playing()
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val grid by vm.liveGrid.collectAsState()
                LiveScreen(LiveScreenUi(p, grid, playing = true), LiveActions(press = vm::pressLive, retract = vm::retractLive))
            }
        }
        val at = scenes.map { compose.onNodeWithTag("live_pad_${key}_$it").fetchSemanticsNode().boundsInRoot.center }
        compose.onRoot().performTouchInput { at.forEachIndexed { finger, where -> down(finger, where) } }
        compose.waitForIdle()
        assertEquals("the fingers down launch", scenes.last(), waiting(vm))
        compose.onRoot().performTouchInput {
            repeat(6) {
                at.indices.forEach { finger -> updatePointerBy(finger, Offset(0f, -30f)) }
                move()
            }
            at.indices.forEach { finger -> up(finger) }
        }
        compose.waitForIdle()
        return waiting(vm)
    }

    /** Witness: on the page, a one-finger scroll leaves nothing waiting. */
    @Test
    fun onThePageOneFingerScrollingLaunchesNothing() = assertNull(scrolledOnThePage(1))

    @Test
    fun onThePageTwoFingersScrollingLaunchNothing() = assertNull("cell waiting after a two-finger scroll", scrolledOnThePage(1, 2))

    /** A cell under a row, both slid: the cell first, then the row. */
    @Test
    fun aCellThenARowSlidingLaunchNothing() {
        val vm = playing()
        down(vm, key, 1)
        down(vm, null, 2)
        slid(vm, key, 1)
        assertEquals("the row, still held, waits", 2, waiting(vm))
        slid(vm, null, 2)
        assertNull("something waiting though both fingers scrolled", waiting(vm))
    }

    /** A cell, a row, then a cell of the same column: what is still held waits, then nothing. */
    @Test
    fun aRowBetweenTwoCellsSlidingLaunchesNothing() {
        val vm = playing()
        down(vm, key, 1)
        down(vm, null, 2)
        down(vm, key, 0)
        slid(vm, key, 1)
        slid(vm, null, 2)
        assertEquals("the last cell, still held, waits", 0, waiting(vm))
        slid(vm, key, 0)
        assertNull("something waiting though every finger scrolled", waiting(vm))
    }

    /** What waited before the fingers waits again. */
    @Test
    fun whatWaitedBeforeTheFingersWaitsAgain() {
        val vm = playing()
        vm.launchPad(key, 2)
        down(vm, key, 1)
        down(vm, key, 0)
        slid(vm, key, 1)
        slid(vm, key, 0)
        assertEquals(2, waiting(vm))
    }

    /** Launched on its line meanwhile: it stays, and nothing more waits. */
    @Test
    fun whatHasAlreadyStartedStays() {
        val vm = playing()
        down(vm, key, 1)
        down(vm, key, 2)
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 2, 16)
        slid(vm, key, 1)
        slid(vm, key, 2)
        assertEquals(2, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).playing)
        assertNull(waiting(vm))
    }
}
