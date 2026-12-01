package com.pocketstudio.app.perf

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

    /**
     * Frames (of a 60 Hz clock) that carried a change, over [ms]. REV-8 (tour 10): the clock must already be held when
     * the screen is set ([held]): with it running, Compose's test policy cancels every infinite animation at its first
     * frame, and a light that asked for every frame counted none (the test could not turn red).
     */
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

    /** The clock held before anything is set: infinite animations then run, frame by frame, as on the phone. */
    private fun held(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { content() } }
    }

    private fun assertOnTheGrid(what: String) {
        val changed = framesWithChange(2000)
        assertTrue("$what: at most one frame per step of what moves: $changed of 125", changed <= 64)
    }

    /** A float read where it is drawn (what a light does). */
    @androidx.compose.runtime.Composable
    private fun Drawn(v: androidx.compose.runtime.State<Float>) {
        androidx.compose.foundation.layout.Box(
            androidx.compose.ui.Modifier.size(10.dp).drawBehind { drawRect(Color.Red, alpha = v.value.coerceIn(0f, 1f)) },
        )
    }

    /** REV-8: the measure turns red on a light that asks for every frame (an infinite transition, as before tour 10). */
    @Test fun aLightAtEveryFrameIsCaught() {
        held {
            Drawn(rememberInfiniteTransition(label = "control").animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "control"))
        }
        val changed = framesWithChange(2000)
        assertTrue("a light at every frame changes on (nearly) every frame: $changed of 125", changed > 100)
    }

    /** ANIM-1: while recording, the red light blinks on the grid. */
    @Test fun theRecordingLightBlinksOnTheGrid() {
        held { com.pocketstudio.app.record.RecDot() }
        assertOnTheGrid("record light")
    }

    /** ANIM-2: Pad Live's pads, playing, light on the grid. */
    @Test fun padLivePadsLightOnTheGrid() {
        held { com.pocketstudio.app.padlive.PadLiveScreen(padUi(), com.pocketstudio.app.padlive.PadLiveActions(), clockOf = { 0 }) }
        assertOnTheGrid("Pad Live")
    }

    /** ANIM-3: « Fête » lights on the grid. */
    @Test fun partyLightsOnTheGrid() {
        held {
            com.pocketstudio.app.padlive.PartyScreen(
                padUi(), com.pocketstudio.app.padlive.PadLiveActions(), clockOf = { 0 },
                levels = androidx.compose.runtime.remember { com.pocketstudio.app.padlive.PadLevels() }, readLevels = null, leave = {},
            )
        }
        assertOnTheGrid("party")
    }

    /** ANIM-4: the challenge's tempo light beats on the grid. */
    @Test fun theChallengesTempoLightBeatsOnTheGrid() {
        held { com.pocketstudio.app.padlive.TempoLight(120.0, on = true) }
        assertOnTheGrid("tempo light")
    }

    /** ANIM-5: Acid's knob shown from a lane breathes on the grid. */
    @Test fun acidsFocusBreathesOnTheGrid() {
        held { Drawn(com.pocketstudio.app.acid.rememberFocusPulse(true)) }
        assertOnTheGrid("acid focus")
    }

    /** ANIM-6: the guide's halo beats on the grid. */
    @Test fun theGuidesHaloBeatsOnTheGrid() {
        held { Drawn(com.pocketstudio.app.guide.rememberGuideBeat(true)!!) }
        assertOnTheGrid("guide halo")
    }

    private fun padUi(): com.pocketstudio.app.padlive.PadLiveUi {
        val pads = com.pocketstudio.model.PadLive.placed(
            com.pocketstudio.model.LivePads(), 0,
            com.pocketstudio.model.LiveStarter.PADS.mapIndexed { i, p -> com.pocketstudio.model.LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot) },
        )
        return com.pocketstudio.app.padlive.PadLiveUi(
            pads, List(com.pocketstudio.model.LivePads.ALL) { if (it < 2) 2 else 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 124.0, beatsPerBar = 4,
        )
    }

    @Test fun liveGridClockStepsOnTheGridOfWhatMoves() {
        val p = Project(
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(1, 4))), scene = 0,
        ).sanitized()
        held { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 3, playing = true, reducedMotion = false), LiveActions()) }
        assertOnTheGrid("Live")
    }

}
