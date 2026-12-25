package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C06, CMA-54 (« Pendant la lecture, « Montrer le réglage » montre le Cutoff qui suit la courbe »): the filter's
 * knob, reached from its curve while the song plays, sits where the curve has it now, not where it was set.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-xxhdpi")
class C06PlayedCutoffTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun forget() { PlayedCurves.ui = null }

    private val cutoff = AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0)

    private fun shown(step: Int): Float {
        val filter = Insert.of(EffectType.FILTER).let { it.copy(params = it.params.toMutableList().also { p -> p[0] = 0.9f }) }
        val channel = Channel().copy(inserts = listOf(filter) + Channel().inserts.drop(1))
        val curve = AutomationLane(cutoff, values = List(AutomationLane.STEPS) { if (it < 16) 0.2f else null })
        PlayedCurves.ui = AutomationUi(listOf(curve), 16, playStep = { step })
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalControlSpot provides cutoff) {
                    Column(Modifier.height(600.dp).verticalScroll(rememberScrollState())) { EffectsBox(0, channel, MixerActions()) }
                }
            }
        }
        compose.waitForIdle()
        return compose.onNodeWithTag("fxp_0_0_0", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.ProgressBarRangeInfo].current
    }

    @Test
    fun playingTheKnobFollowsTheCurve() = assertEquals(0.2f, shown(4), 0.001f)

    @Test
    fun stoppedTheKnobIsAsSet() = assertEquals(0.9f, shown(-1), 0.001f)
}
