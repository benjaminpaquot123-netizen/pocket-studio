package com.pocketstudio.app.synth

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot P-26, V2-213: « J'ajoute la piste 303 : Annuler la retire. » Its tile only opens the editor: the track comes with its
 * first step, and « Annuler » takes that away. The tile says so.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2000dp")
class P26AcidTileTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theTileSaysWhenTheTrackComesAndHowItGoes() {
        compose.setContent { PocketStudioTheme { TrackAddChoices(onPick = { _, _ -> }, onDismiss = {}, acid = {}) } }
        compose.onNodeWithText("Écris une première case : la piste apparaît, et « Annuler » la retire.", useUnmergedTree = true).assertExists()
    }
}
