package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R, T8-tuto (PLAN:161, « La grille ne bouge pas toute seule pendant que je lis la consigne »): the song
 * plays on while the tutorial's instruction is read; the pad's grid stays on the bar it shows, from its very first
 * frame (its « Suivre » was on for that frame) and while the playhead goes through the next bar.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RTutoGridStillTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        TutoHints.active = false
        TutoHints.cells = null
        TutoHints.step = null
    }

    private fun shown(step: Int) = compose.onAllNodesWithTag("step_$step", useUnmergedTree = true).fetchSemanticsNodes().size

    private fun still(cells: Pair<Int, Set<Int>>?) {
        TutoHints.active = true
        TutoHints.step = "read"
        TutoHints.cells = cells
        val p = Project(drums = DrumPattern(steps = 32, lanes = List(DrumPattern().lanes.size) { DrumLane() }))
        var now by mutableIntStateOf(20)
        val bars = mutableListOf<Int>()
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = p, transport = TransportUi(playing = true, selectedPad = 0), live = { LiveUi(currentStep = now) }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        // Each frame from the first: the bar drawn.
        repeat(12) { i ->
            compose.mainClock.advanceTimeByFrame()
            bars += if (shown(0) > 0) 0 else if (shown(16) > 0) 1 else -1
            now = (20 + i * 3) % 32
        }
        assertEquals("the bar shown, frame after frame: $bars", List(bars.size) { 0 }, bars)
    }

    @Test fun whileReadingAnInstruction() = still(null)

    @Test fun whileDottedCellsWait() = still(0 to setOf(4))
}
