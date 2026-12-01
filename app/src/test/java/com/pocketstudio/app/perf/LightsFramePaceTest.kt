package com.pocketstudio.app.perf

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.app.ui.RecPulseKey
import com.pocketstudio.app.ui.TopBar
import com.pocketstudio.app.ui.TopBarActions
import com.pocketstudio.app.ui.TopBarUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Report 0.22.1-7 (« lumières images »): slow frames on Sons 54 %, Mix 73 %, Live 100 % (594 frames in 5 s: one at
 * each vsync of a 120 Hz phone). Two lights asked for every frame: the top bar's record dot pulsed on each frame even
 * when nothing was recorded (its pulse drawn with the bar on every tab), and Live's grid clock stepped on each frame
 * while the song played. The dot is still when nothing records, and both now step on the shared grid of what moves.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h873dp")
class LightsFramePaceTest {
    @get:Rule val compose = createComposeRule()

    /** Frames (of a 60 Hz clock) that carried a change, over [ms]. */
    private fun framesWithChange(ms: Long): Int {
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(500)
        val frames = HashSet<Long>()
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / 16 }
        try {
            var t = 0L
            while (t < ms) { compose.mainClock.advanceTimeBy(16); t += 16 }
        } finally { obs.dispose() }
        return frames.size
    }

    /** Under Robolectric an infinite animation never steps (its frames are not given): its state is read instead. */
    @Test fun theRecordDotIsStillWhenNothingRecords() {
        // Animations on (Robolectric's scale may read 0: the dot would stay plain).
        val resolver = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver
        android.provider.Settings.Global.putFloat(resolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        var rec by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme { TopBar(TopBarUi(projectName = "House 3", playing = true, canUndo = true, canRedo = false, recording = rec), TopBarActions()) }
        }
        compose.onNodeWithTag("top_record").assert(SemanticsMatcher.expectValue(RecPulseKey, "still"))
        assertEquals("frames with a change in the top bar, nothing recorded", 0, framesWithChange(2000))
        rec = true
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("top_record").assert(SemanticsMatcher.expectValue(RecPulseKey, "pulsing"))
    }

    @Test fun liveGridClockStepsOnTheGridOfWhatMoves() {
        val p = Project(
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(1, 4))), scene = 0,
        ).sanitized()
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 3, playing = true, reducedMotion = false), LiveActions()) }
        }
        val changed = framesWithChange(2000)
        assertTrue("at most one frame per step of what moves: $changed of 125", changed <= 64)
    }

}
