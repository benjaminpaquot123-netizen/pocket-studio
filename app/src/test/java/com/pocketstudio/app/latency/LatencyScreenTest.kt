package com.pocketstudio.app.latency

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.StreamInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * REV-7 (screen half): the latency screen and its view model without an engine. The audio
 * reconnection itself lives in the native Android host (engine/), outside these JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
class LatencyScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun withoutAnEngineMeasuringDoesNothingAndCancellingIsHarmless() {
        assertFalse("no engine on the host", NativeEngine.isAvailable)
        val vm = LatencyViewModel()
        vm.measure()
        assertEquals(LatencyUiState.Idle, vm.state.value)
        vm.cancel()
        assertEquals(LatencyUiState.Idle, vm.state.value)
    }

    @Test
    fun theButtonMeasuresOnlyWithAnEngineAndNotDuringARun() {
        var state: LatencyUiState by mutableStateOf<LatencyUiState>(LatencyUiState.Idle)
        var available by mutableStateOf(false)
        var asked = 0
        compose.setContent { LatencyScreen(state, StreamInfo(), null, available, { asked++ }) }
        compose.onNodeWithTag("measure").performScrollTo().assertIsNotEnabled()
        available = true
        compose.onNodeWithTag("measure").performScrollTo().assertIsEnabled().performClick()
        assertEquals(1, asked)
        state = LatencyUiState.Running(1, 3)
        compose.onNodeWithTag("measure").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Essai 1… chut !").assertExists()
    }

    @Test
    fun aFailureShowsNoNumberButTheLastSuccessIsMentioned() {
        var state: LatencyUiState by mutableStateOf<LatencyUiState>(
            LatencyUiState.Measured(17.3, listOf(17.1, 17.3, 18.0), ""),
        )
        compose.setContent { LatencyScreen(state, StreamInfo(), 12.5, true, {}) }
        compose.onNodeWithText("17,3 ms").assertExists()
        compose.onNodeWithText("Mesurer à nouveau").assertExists()
        state = LatencyUiState.Failed("Le micro n'entend rien.", "diag")
        compose.onNodeWithText("– ms").assertExists()
        compose.onNodeWithText("Le micro n'entend rien.").assertExists()
        compose.onNodeWithText("Dernière mesure réussie : 12,5 ms").assertExists()
        compose.onNodeWithText("Mesurer la latence").assertExists()
    }
}
