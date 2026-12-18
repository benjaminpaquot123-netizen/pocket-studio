package com.pocketstudio.app.tuto

import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot L32 (LOT-TUTO-RESTES-2): « Y aller » to the roll armed a refocus waiting for the panel to fold; when the panel did
 * not move, it stayed armed and a later, unrelated move of the panel made the roll jump once more. Seen by the user:
 * « Le piano roll ne refait pas un saut de plus quand le panneau du tuto ne bouge pas. »
 */
@RunWith(RobolectricTestRunner::class)
class L32RefocusStillPanelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun move(top: Float, ms: Long) {
        compose.runOnUiThread { TutoHints.panelTop = top; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(ms)
    }

    @Test
    fun aStillPanelLeavesNoJumpForLater() {
        TutoHints.panelTop = 900f
        compose.mainClock.autoAdvance = false
        compose.setContent { TutoRefocusAfterFold() }
        compose.mainClock.advanceTimeBy(500)
        val before = TutoHints.focus
        // « Y aller » while the panel stays where it is (nothing to fold).
        compose.runOnUiThread { TutoHints.armRefocus(); androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(3000)
        assertFalse("a panel that did not move leaves nothing armed", TutoHints.refocusAfterFold)
        // Much later, the panel moves (opened again by the user): the roll does not jump.
        move(600f, 800)
        assertEquals("no extra jump of the roll", before, TutoHints.focus)
    }

    @Test
    fun aFoldStillAsksTheRollOnce() {
        TutoHints.panelTop = 900f
        compose.mainClock.autoAdvance = false
        compose.setContent { TutoRefocusAfterFold() }
        compose.mainClock.advanceTimeBy(500)
        val before = TutoHints.focus
        compose.runOnUiThread { TutoHints.armRefocus(); androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        compose.mainClock.advanceTimeBy(100)
        move(1300f, 100)
        move(1500f, 600)
        assertEquals("the settled fold asks the roll once", before + 1, TutoHints.focus)
        assertFalse(TutoHints.refocusAfterFold)
    }
}
