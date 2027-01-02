package com.pocketstudio.app.perf

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, ANIM-S: « Acid et piano roll n'animent plus chaque image quand rien ne bouge. » The whole screens, the clock
 * held before they are set (so an infinite animation runs frame by frame, as on the phone), nothing playing, no
 * knob shown from a lane: once settled, no frame carries a change.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h873dp")
class Tour11SStillScreensTest {
    @get:Rule val compose = createComposeRule()

    private fun framesWithChange(ms: Long): Int {
        compose.mainClock.advanceTimeBy(3000)
        val frames = HashSet<Long>()
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / 16 }
        try {
            var t = 0L
            while (t < ms) { compose.mainClock.advanceTimeBy(16); t += 16 }
        } finally { obs.dispose() }
        return frames.size
    }

    private fun held(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { content() } }
    }

    @Test fun acidIsStillWhenNothingMoves() {
        held { AcidScreen(AcidPattern(), playing = false, currentStep = -1, selected = 0, actions = AcidActions()) }
        assertEquals("frames with a change on a still Acid screen", 0, framesWithChange(2000))
    }

    @Test fun pianoRollIsStillWhenNothingMoves() {
        val clip = NoteClip(steps = 16, notes = listOf(Note(0, 24, 60), Note(48, 24, 64)))
        held { PianoRoll(clip, emptyList(), -1, PianoRollActions(), gridHeight = 300.dp) }
        assertEquals("frames with a change on a still piano roll", 0, framesWithChange(2000))
    }
}
