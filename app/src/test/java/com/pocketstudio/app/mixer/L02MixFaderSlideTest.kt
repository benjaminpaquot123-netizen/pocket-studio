package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L02, CMA-51 (bloquant, seats at the tuto's « levels » step: « curseur Akkoorden +0,0 dB à 80 % » slid from the
 * fader's middle, « rien »): « Pendant le tuto, quand je glisse le fader d'une piste, il bouge et l'étape avance. »
 * A finger that slides along a fader's slot, held there as one does to set a level (not a quick flick of the page),
 * moves the volume, even when it did not land right on the cap.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class L02MixFaderSlideTest {
    @get:Rule
    val compose = createComposeRule()

    private val volumes = mutableListOf<Pair<Int, Float>>()

    private fun showMix() {
        val actions = MixerActions(setVolume = { ch, v -> volumes += ch to v })
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, actions, strips = BASIC_STRIPS) } }
        }
        compose.waitForIdle()
    }

    /** The bench's « glisse »: down, twelve moves 30 ms apart, up; from the fader's middle, [dy] dp. */
    private fun benchSlide(tag: String, dy: Float) {
        compose.onNodeWithTag(tag).performScrollTo().performTouchInput {
            val from = center
            down(from)
            for (i in 1..12) {
                advanceEventTime(30)
                moveTo(from + Offset(0f, dy * density * i / 12))
            }
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun cma51_aSlideUpFromAFadersMiddleMovesItsVolume() {
        showMix()
        volumes.clear()
        benchSlide("volume_1", -40f)
        assertTrue("the slide from the middle of the fader did not move its volume: $volumes", volumes.any { it.first == 1 && it.second > 0.8f })
    }

    @Test
    fun cma51_aSlideDownFromAFadersMiddleMovesItsVolume() {
        showMix()
        volumes.clear()
        benchSlide("volume_2", 40f)
        assertTrue("the slide from the middle of the fader did not move its volume: $volumes", volumes.any { it.first == 2 && it.second < 0.8f })
    }
}
