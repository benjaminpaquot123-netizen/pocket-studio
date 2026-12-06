package com.pocketstudio.app.tuto

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 10, ANIM-7: the amber ring that shows the cell to touch (and the control « Je le fais » rings) pulsed with an
 * infinite transition, which asks for a frame at every vsync (120 a second on a 120 Hz phone) while the tuto waits.
 * It now steps on the shared grid of what moves, as the app's other lights ([com.pocketstudio.app.perf.LightsFramePaceTest]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h873dp")
class Tour10TutoPaceTest {
    @get:Rule val compose = createComposeRule()

    /** The clock held before anything is set: infinite animations then run frame by frame, as on the phone. */
    private fun held(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { content() } }
    }

    /** Frames (of a 60 Hz clock) that carried a change, over 2 s. */
    private fun framesWithChange(): Int {
        compose.mainClock.advanceTimeBy(500)
        val frames = HashSet<Long>()
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / 16 }
        try {
            var t = 0L
            while (t < 2000) { compose.mainClock.advanceTimeBy(16); t += 16 }
        } finally { obs.dispose() }
        return frames.size
    }

    private fun assertOnTheGrid(what: String) {
        val changed = framesWithChange()
        assertTrue("$what: at most one frame per step of what moves: $changed of 125", changed in 1..64)
    }

    @Test fun theCellRingPulsesOnTheGrid() {
        held { androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.androidxSize()) { TutoHintCell(Color.Red, ring = true) } }
        assertOnTheGrid("cell ring")
    }

    @Test fun theDoItRingPulsesOnTheGrid() {
        held { TutoSpotRing(Rect(10f, 10f, 80f, 60f)) }
        assertOnTheGrid("« Je le fais » ring")
    }
}

private fun androidx.compose.ui.Modifier.androidxSize() = this.then(androidx.compose.ui.Modifier.size(40.dp))
