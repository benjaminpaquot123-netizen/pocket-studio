package com.pocketstudio.app.analysis

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F55, CMA-53: « Pendant la lecture, l'analyseur montre la courbe Graves · Médiums · Aigus. »
 * The analyser opens at the foot of the master card, below the fold on a phone: tapping its chip
 * changed nothing the user could see. Once shown, it brings itself into view.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class F55AnalyserShownTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theAnalyserOpenedBelowTheFoldIsSeenWithItsCurve() {
        var open by mutableStateOf(false)
        val playing = FloatArray(40) { -20f - it }
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(1600.dp))
                    if (open) SpectrumView(playing)
                    Spacer(Modifier.height(600.dp))
                }
            }
        }
        compose.waitForIdle()
        open = true
        compose.waitForIdle()
        compose.onNodeWithTag("spectrum").assertIsDisplayed()
        compose.onNodeWithTag("spectrum_legend", useUnmergedTree = true).assertIsDisplayed()
    }
}
