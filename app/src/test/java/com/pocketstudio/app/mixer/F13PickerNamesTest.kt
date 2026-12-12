package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F13, DIALOG-02 (tour 3, screen 41: the picker said « Synth » › « Filter (Sweep) » where the tuto said « Acid 303 » ›
 * « Cutoff »): choosing a curve, the track and the setting carry the tuto's names (« Acid 303 » › « Coupure »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class F13PickerNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun thePickerNamesTheAcidTrackAndItsCutoffAsTheTutoDoes() {
        val p = acidTechnoSong()
        val strips = mixerStrips(p)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TargetPickerContent(emptySet(), p.mixer.channels, p.mixer.master, strips, {}, {}, preferred = AutoTarget.ACID_CHANNEL)
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("pick_track_${AutoTarget.ACID_CHANNEL}").assertIsSelected().assertTextContains(DefaultNames.ACID)
        compose.onNodeWithTag("pick_${AutoTarget.acid(0).pack()}", useUnmergedTree = false).assertTextContains("Coupure", substring = true)
    }
}
