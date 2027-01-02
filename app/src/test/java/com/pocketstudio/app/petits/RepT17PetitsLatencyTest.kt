package com.pocketstudio.app.petits

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.latency.LatencyScreen
import com.pocketstudio.app.latency.LatencyUiState
import com.pocketstudio.engine.StreamInfo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot REP-T17-PETITS, T17-53: « Mesurer la latence » greyed says why. */
@RunWith(RobolectricTestRunner::class)
class RepT17PetitsLatencyTest {
    @get:Rule val compose = createComposeRule()

    private val why = "Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la."

    @Test
    fun theGreyedButtonSaysWhyAndTheActiveOneDoesNot() {
        var available by mutableStateOf(true)
        compose.setContent { LatencyScreen(LatencyUiState.Idle, StreamInfo(), null, available, {}) }
        compose.onNodeWithTag("measure").performScrollTo().assertIsEnabled()
        compose.onNodeWithText(why).assertDoesNotExist()
        available = false
        compose.onNodeWithTag("measure").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText(why).performScrollTo().assertIsDisplayed()
    }
}
