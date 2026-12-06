package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PadLight
import com.pocketstudio.ui.padLight
import com.pocketstudio.ui.rememberBreath
import com.pocketstudio.ui.rememberPadLight
import com.pocketstudio.ui.rememberPeakHold
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Report 0.22.1 (« Mémoire et images lentes »: Sons 58 %, Mix 76 % of frames over 16 ms on a 120 Hz phone, 596 and
 * 458 frames in 5 s, even Live and Projets drawing 120 frames a second): playing, the beat's breath, a falling meter
 * peak, a pad's light fading and the finger's ripple asked for a new frame at every frame the screen offers, so the
 * whole window drew 120 times a second and a phone a little over 8 ms a frame piled them up. What moves between the
 * engine's readings changes at most about 30 times a second: the window draws at that pace, the movement stays smooth.
 */
@RunWith(RobolectricTestRunner::class)
class MovingPaceTest {
    @get:Rule
    val compose = createComposeRule()

    /** State changes applied while the clock runs [ms] (frame by frame). */
    private fun changesDuring(ms: Long): Int {
        var changes = 0
        val handle = Snapshot.registerApplyObserver { changed, _ -> if (changed.isNotEmpty()) changes++ }
        compose.mainClock.advanceTimeBy(ms)
        handle.dispose()
        return changes
    }

    private fun check(what: String, ms: Long, changes: Int) {
        val max = (ms * MAX_PER_SECOND / 1000).toInt() + 1
        println("$what : $changes changes in $ms ms")
        assertTrue("$what changed $changes times in $ms ms (at most $max: what moves between readings moves about 30 times a second)", changes <= max)
        assertTrue("$what did not move at all in $ms ms", changes >= 2)
    }

    @Test
    fun theBeatsBreathMovesAboutThirtyTimesASecond() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            rememberBreath(playing = { true }, step = { (compose.mainClock.currentTime / 125).toInt() }, bpm = { 120f })
        }
        compose.mainClock.advanceTimeBy(200)
        check("Breath", 1000, changesDuring(1000))
    }

    @Test
    fun aFallingPeakMovesAboutThirtyTimesASecond() {
        compose.mainClock.autoAdvance = false
        val level = mutableFloatStateOf(1f)
        compose.setContent { rememberPeakHold { level.floatValue } }
        compose.mainClock.advanceTimeBy(100)
        level.floatValue = 0f
        compose.mainClock.advanceTimeBy(800) // past the hold
        check("Peak", 1000, changesDuring(1000))
    }

    @Test
    fun aPadsLightGoesOutAtThePaceOfTheReadings() {
        compose.mainClock.autoAdvance = false
        val playing = mutableStateOf(true)
        compose.setContent { Box(Modifier.size(80.dp).padLight(rememberPadLight(), Color.Red, playing = playing.value, veil = playing.value)) }
        compose.mainClock.advanceTimeBy(500)
        playing.value = false
        check("Pad light", PadLight.LIGHT_OUT_MS.toLong() + 50, changesDuring(PadLight.LIGHT_OUT_MS.toLong() + 50))
    }

    @Test
    fun theFingersRippleMovesAtThePaceOfTheReadings() {
        compose.mainClock.autoAdvance = false
        var light: PadLight? = null
        compose.setContent { light = rememberPadLight().also { Box(Modifier.size(80.dp).padLight(it, Color.Red, playing = false)) } }
        compose.mainClock.advanceTimeBy(100)
        light!!.touch(Offset(10f, 10f))
        check("Ripple", PadLight.RIPPLE_MS.toLong() + 50, changesDuring(PadLight.RIPPLE_MS.toLong() + 50))
    }

    private companion object {
        const val MAX_PER_SECOND = 35
    }
}
