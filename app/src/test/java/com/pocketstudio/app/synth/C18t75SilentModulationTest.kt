package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.MultiPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.TrackLayer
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
 * Lot C18T-75 (C18-rythme-345): « Modul. » reaches the synth, Plaits and the layers only (InstrumentTrack.h, setExpression). On a track
 * played by a sound file or by the 808 the slider moves and nothing changes; « Bend », beside it, does work.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h3000dp")
class C18t75SilentModulationTest {
    @get:Rule
    val compose = createComposeRule()

    /** « bend » and « mod »: those a finger can move. */
    private fun live(engine: Int, sampled: SampledPatch = SampledPatch(), bank: InstrumentChoice? = null, track: InstrumentTrack? = null): List<String> {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(2_800.dp)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(), play = PlayUi(),
                        instrument = InstrumentUi(LibraryState.Missing, bank, synthEngine = engine, sampled = sampled),
                        tracks = track?.let { TracksUi(listOf(it), it.id) },
                    )
                }
            }
        }
        repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
        return listOf("bend", "mod").filter { t ->
            compose.onAllNodes(hasTestTag(t)).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Disabled) == null }
        }
    }

    @Test
    fun control_theSynthHasBoth() = assertEquals(listOf("bend", "mod"), live(InstrumentTrack.ENGINE_SYNTH))

    @Test
    fun control_plaitsHasBoth() = assertEquals(listOf("bend", "mod"), live(1))

    /** Green control: no sound chosen yet, the track still plays its synth, which reads the modulation. */
    @Test
    fun control_aSampleTrackWithoutSoundHasBoth() = assertEquals(listOf("bend", "mod"), live(InstrumentTrack.ENGINE_SAMPLED))

    @Test
    fun aTrackPlayedByASoundFileOffersNoSilentModulation() =
        assertEquals(listOf("bend"), live(InstrumentTrack.ENGINE_SAMPLED, SampledPatch(file = "c18.wav", name = "Son essai")))

    @Test
    fun aTrackPlayedByThe808OffersNoSilentModulation() = assertEquals(listOf("bend"), live(4))

    @Test
    fun aTrackPlayedByABankOffersNoSilentModulation() =
        assertEquals(listOf("bend"), live(InstrumentTrack.ENGINE_SYNTH, bank = InstrumentChoice(0, 0, "Piano", "generaluser")))

    @Test
    fun aTrackPlayedByARealInstrumentOffersNoSilentModulation() = assertEquals(
        listOf("bend"),
        live(InstrumentTrack.ENGINE_MULTI, track = InstrumentTrack(1, "A", engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("piano", "Piano"))),
    )

    @Test
    @Config(qualifiers = "w900dp-h400dp-land")
    fun lyingDownThe808OffersNoSilentModulation() = assertEquals(listOf("bend"), live(4))

    private fun layered(mute: Boolean) = InstrumentTrack(
        1, "A", engine = InstrumentTrack.ENGINE_808, layers = listOf(TrackLayer(LayerSound(), mute = mute)),
    )

    /** A synth laid over the 808 hears the modulation: it stays offered. */
    @Test
    fun control_aSynthLayerKeepsTheModulation() = assertEquals(listOf("bend", "mod"), live(4, track = layered(mute = false)))

    @Test
    fun aMutedSynthLayerDoesNot() = assertEquals(listOf("bend"), live(4, track = layered(mute = true)))
}
