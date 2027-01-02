package com.pocketstudio.app.rvm

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.rhythm.PadSheetActions
import com.pocketstudio.app.rhythm.PadSheetContent
import com.pocketstudio.app.rhythm.padSheetUi
import com.pocketstudio.model.PadLayer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * LOT-AUDIT-3-1 (pad fitted to the tempo): a pad « calé au tempo » plays its fitted copy only, its layers wait.
 * Its sheet offered « Ajouter une couche » all the same, a layer never heard. Now it says why they wait, and
 * offers none.
 */
@RunWith(RobolectricTestRunner::class)
class RvmPadLayerFittedTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aPadFittedToTheTempoSaysItsLayersWait() {
        val pad = PadSample("a.wav", "Boucle", fitBeats = 4, layers = listOf(PadLayer("b.wav", "Fort", 100)))
        val p = Project().let { it.copy(drums = it.drums.withSample(1, pad)) }
        compose.setContent { PadSheetContent(padSheetUi(p, 1, listOf("Kick 1", "Kick 2"), pro = true), PadSheetActions(), close = {}) }
        compose.onNodeWithTag("pad_layers_fitted").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("pad_layer_add").assertDoesNotExist()
    }

    @Test
    fun aPadAtItsOwnSpeedStillOffersALayer() {
        val p = Project().let { it.copy(drums = it.drums.withSample(1, PadSample("a.wav", "Kick"))) }
        compose.setContent { PadSheetContent(padSheetUi(p, 1, listOf("Kick 1", "Kick 2"), pro = true), PadSheetActions(), close = {}) }
        compose.onNodeWithTag("pad_layer_add").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("pad_layers_fitted").assertDoesNotExist()
    }
}
