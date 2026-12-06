package com.pocketstudio.app.guide

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, ANIM-Guide: « La lueur du guide n'anime plus chaque image quand rien ne bouge. » Between two double beats
 * (about two thirds of each period) the edge is still: no frame carries a change then; the beats still move.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h873dp")
class Tour11GuideGlowRestTest {
    @get:Rule val compose = createComposeRule()

    @Test fun theGuidesEdgeRestsBetweenBeats() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PocketStudioTheme {
                val beat = rememberGuideBeat(true)!!
                Box(Modifier.size(10.dp).drawBehind { drawRect(Color.Red, alpha = GuideHeartbeat.beat(beat.value).coerceIn(0f, 1f)) })
            }
        }
        compose.mainClock.advanceTimeBy(500)
        val frames = HashSet<Long>()
        val obs = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) frames += compose.mainClock.currentTime / 16 }
        try {
            var t = 0L
            while (t < 2800) { compose.mainClock.advanceTimeBy(16); t += 16 }
        } finally { obs.dispose() }
        // Two periods of 1400 ms: the beats last about 490 ms of each, on a grid of about 33 ms (at most ~30 steps).
        assertTrue("guide edge: ${frames.size} frames with a change in 2.8 s: it moves while it rests", frames.size <= 40)
        assertTrue("guide edge: it no longer beats at all", frames.size >= 4)
    }
}
