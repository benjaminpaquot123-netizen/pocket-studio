package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L28, CMA-51 (bloquant): « Pendant le tuto, quand je glisse le fader d'une piste, il bouge et l'étape avance. »
 * F024 option A stays (a slide from a fader's middle scrolls the Mix, DECISIONS 2026-12-05): the tutorial adapts, its
 * volumes step takes the fader from anywhere on it, as the seat slid it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class L28TutoFaderTest {
    @get:Rule
    val compose = createComposeRule()

    private val changes = mutableListOf<Float>()

    @After
    fun clear() = TutoHints.reset()

    private fun slideFromTheMiddle() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(640.dp).verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(300.dp))
                    var v by remember { mutableFloatStateOf(0.8f) }
                    VerticalFader(v, { v = it; changes += it }, { 0f }, "Volume", "fader")
                    Spacer(Modifier.height(900.dp))
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("fader").performScrollTo()
        compose.waitForIdle()
        changes.clear()
        // The seat's gesture: from the middle of the travel (the cap at 0 dB, far above), down.
        compose.onNodeWithTag("fader").performTouchInput {
            swipe(Offset(width * 0.5f, height * 0.6f), Offset(width * 0.5f, height * 0.95f), durationMillis = 500)
        }
        compose.waitForIdle()
    }

    @Test
    fun cma51_duringAVolumesStepASlideFromTheFadersMiddleLowersIt() {
        TutoHints.active = true
        TutoHints.strip = 1
        slideFromTheMiddle()
        assertTrue("the tutorial's fader did not follow the finger: $changes", changes.isNotEmpty() && changes.last() < 0.7f)
    }

    @Test
    fun cma51_outsideTheTutorialTheSameSlideStillMovesNothing() {
        slideFromTheMiddle()
        assertTrue("F024: the fader moved while the page was slid: $changes", changes.isEmpty())
    }
}
