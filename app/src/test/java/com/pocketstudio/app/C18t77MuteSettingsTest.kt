package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.synth.SynthActions
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * C18-rythme: the card « Réglages du son » holds the synth's own settings (wave, filter, envelope). A track
 * played by a sound file or by the 808 never plays its synth, so these settings change nothing heard.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h3000dp")
class C18t77MuteSettingsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun cards(engine: Int, sampled: SampledPatch = SampledPatch()): Int {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(2_800.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(),
                        instrument = InstrumentUi(LibraryState.Missing, null, synthEngine = engine, sampled = sampled),
                    )
                }
            }
        }
        repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
        return compose.onAllNodes(hasText("Réglages du son", ignoreCase = true)).fetchSemanticsNodes().size
    }

    /** Green control: the synth plays, its settings are there. */
    @Test
    fun control_theSynthHasItsSettings() = assertEquals(1, cards(InstrumentTrack.ENGINE_SYNTH))

    /** Green control: no sound chosen yet, the track still plays its synth. */
    @Test
    fun control_aSampleTrackWithoutSoundStillHasThem() = assertEquals(1, cards(InstrumentTrack.ENGINE_SAMPLED))

    /** Green control: Plaits plays, the synth's settings are already put away. */
    @Test
    fun control_plaitsDoesNotShowThem() = assertEquals(0, cards(1))

    @Test
    fun aTrackPlayedByASoundFileDoesNotShowTheSynthsSettings() =
        assertEquals("cards of settings nobody hears", 0, cards(InstrumentTrack.ENGINE_SAMPLED, SampledPatch(file = "c18.wav", name = "Son essai")))

    @Test
    fun aTrackPlayedByThe808DoesNotShowTheSynthsSettings() =
        assertEquals("cards of settings nobody hears", 0, cards(4))
}
