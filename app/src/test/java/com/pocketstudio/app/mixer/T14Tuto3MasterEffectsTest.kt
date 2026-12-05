package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 14, N34 (seat lotB/a #133): « Y aller » on a step asking for an effect on the master (phonk, « Écrêteur doux »)
 * rang « Sortie générale », its « Effets » fold stayed shut. Acceptance: « Y aller ouvre l'endroit où ajouter l'effet. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T14Tuto3MasterEffectsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() { TutoHints.masterEffects = false }

    @Test
    fun aStepAskingForAMasterEffectUnfoldsTheMastersEffects() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.size(400.dp, 890.dp)) { MixerScreen(Project().mixer.channels, { FloatArray(17) }, MixerActions()) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_chain_$MASTER_CHANNEL").assertDoesNotExist()
        TutoHints.masterEffects = true
        compose.waitForIdle()
        compose.onNodeWithTag("fx_chain_$MASTER_CHANNEL").assertExists("a master-effect step left the master's « Effets » folded")
    }
}
