package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, T5-Fb-13 (RECETTE tel-14 ❌, 2026-11-08: the curve's dial moved, « Envoi réverbe » in the effects
 * stayed at 0 %): « Pendant la lecture, le curseur d'automation avance avec la musique. » The effects opened
 * over the mixer (« Voir le réglage ») show the send where its curve is now, and the set value once stopped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-xxhdpi")
class Tour11R2AutomationFollowTest {
    @get:Rule
    val compose = createComposeRule()

    private fun sendShown(): Float =
        compose.onNodeWithTag("send_0_0", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.ProgressBarRangeInfo].current

    @Test
    fun theSendFollowsItsCurveWhilePlaying() {
        // A reverb send curve on the drums: 0 % on the first step, rising to 75 % on step 8.
        val ramp = List(AutomationLane.STEPS) { s -> if (s < 16) (s.coerceAtMost(8) / 8f) * 0.75f else null }
        val lane = AutomationLane(AutoTarget(AutoTarget.SEND, 0, 0), values = ramp)
        var step by mutableIntStateOf(-1)
        compose.setContent {
            PocketStudioTheme {
                Column {
                    Column(Modifier.height(300.dp)) {
                        MixerScreen(
                            List(5) { Channel() }, { FloatArray(NativeEngine.METERS) }, MixerActions(),
                            automation = AutomationUi(listOf(lane), 16, playStep = { step }),
                        )
                    }
                    // The effects sheet « Voir le réglage » opens over the mixer (AppRoot's « Effets · piste »).
                    EffectsBox(0, Channel(), MixerActions())
                }
            }
        }
        compose.waitForIdle()
        assertEquals("stopped: the send as set", 0f, sendShown(), 0.001f)
        step = 8
        compose.waitForIdle()
        assertEquals("playing step 8: where the curve is", 0.75f, sendShown(), 0.001f)
        step = 4
        compose.waitForIdle()
        assertEquals("playing step 4: the curve half way", 0.375f, sendShown(), 0.001f)
        step = -1
        compose.waitForIdle()
        assertEquals("stopped again: the send as set", 0f, sendShown(), 0.001f)
    }
}
