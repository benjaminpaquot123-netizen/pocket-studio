package com.pocketstudio.app.mixer

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.SimpleTrack
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt

/**
 * F13, CMA-75 (seat t9-30 a#65, « mix_fader_7 »: six small slides gave « rien, −1, −1, −3, rien, −2 »):
 * a small slide on a fader of the simple Mix sets it one step (1 dB), with no dead zone and no jump.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi", fontScale = 1.0f)
class F13SimpleFaderStepTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<Float>()
    private val tracks = mutableStateOf(simpleTracks(acidTechnoSong()))

    private fun show() {
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        compose.setContent {
            PocketStudioTheme {
                val ui = SimpleMixUi("Acid techno", tracks.value, emptyMap(), 0f, false, null, null)
                SimpleMixScreen(
                    ui, { meters }, { loudness },
                    SimpleMixActions(setVolume = { ch, v ->
                        calls += v
                        tracks.value = tracks.value.map { t ->
                            if (t.ch != ch) t else SimpleTrack(t.key, t.ch, t.name, t.color, v, t.mute, t.solo, t.pads, t.deletable)
                        }
                    }),
                    words = { OutputWords.GOOD },
                )
            }
        }
        compose.waitForIdle()
    }

    private fun volume(ch: Int) = tracks.value.first { it.ch == ch }.volume

    /** Slides [tag] from its cap by [dyDp] (+: down), as a finger would, just past the touch slop. */
    private fun slide(tag: String, ch: Int, dyDp: Float) {
        compose.onNodeWithTag(tag).performScrollTo().performTouchInput {
            val pad = 6f * density
            val cap = Offset(centerX, pad + (1f - volume(ch)) * (height - 2 * pad))
            swipe(cap, cap + Offset(0f, dyDp * density), durationMillis = 300)
        }
        compose.waitForIdle()
    }

    private fun wholeDb(v: Float) = GuideLevels.faderDb(v).roundToInt()

    @Test
    fun aSmallSlideSetsTheFaderOneStepEveryTime() {
        show()
        val t = tracks.value[1]
        val tag = "mix_fader_${t.ch}"
        val seen = mutableListOf<Int>()
        // Three short slides (about 1,5 dB of travel each) then three very short ones, under the touch slop.
        listOf(12f, 12f, 12f, 4f, 4f, 4f).forEach { dy ->
            val before = wholeDb(volume(t.ch))
            slide(tag, t.ch, dy)
            seen += wholeDb(volume(t.ch)) - before
        }
        assertEquals("six small slides down, one step each: $seen ${calls.take(10)} from ${t.volume}", List(6) { -1 }, seen)
        val up = mutableListOf<Int>()
        repeat(3) {
            val before = wholeDb(volume(t.ch))
            slide(tag, t.ch, -4f)
            up += wholeDb(volume(t.ch)) - before
        }
        assertEquals("three small slides up, one step each: $up", List(3) { 1 }, up)
    }

    /** Review: a sideways swipe from a cap scrolls the strips; it must not nudge the volume on its way. */
    @Test
    fun aSidewaysSwipeFromTheCapLeavesTheVolume() {
        show()
        val t = tracks.value[1]
        val before = volume(t.ch)
        compose.onNodeWithTag("mix_fader_${t.ch}").performScrollTo().performTouchInput {
            val pad = 6f * density
            val cap = Offset(centerX, pad + (1f - before) * (height - 2 * pad))
            swipe(cap, cap + Offset(-80f * density, 6f * density), durationMillis = 300)
        }
        compose.waitForIdle()
        assertEquals("the sideways swipe moved the volume: $calls", before, volume(t.ch), 0f)
    }

    /** Review: a slide all the way up reaches the top. */
    @Test
    fun aSlideToTheTopReachesIt() {
        assertEquals(1f, faderStep(0.8f, 1f), 0f)
        assertEquals(1f, faderStep(0.8f, 1.2f), 0f)
    }
}
