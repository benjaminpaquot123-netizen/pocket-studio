package com.pocketstudio.app.rhythm

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.app.instruments.RealInstrumentItem
import com.pocketstudio.app.instruments.RealInstrumentsUi
import com.pocketstudio.app.instruments.RealState
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the instrument panel and « Tous les pads ». Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeEcransTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private val entry get() = MultiInstruments.KNOWN.first()

    private fun real(previewing: Boolean = false) = RealInstrumentsUi(listOf(RealInstrumentItem(entry, RealState.Ready(), previewing = previewing)))

    /** A track playing a bank's instrument, « Instruments réels » touched: they are shown. */
    @Test
    fun realInstrumentsAreShownFromATrackPlayingABank() {
        val ui = InstrumentUi(LibraryState.Missing, InstrumentChoice(0, 0, "Piano", "generaluser"), real = real())
        compose.setContent { PocketStudioTheme { InstrumentPanel(ui) } }
        compose.onNodeWithTag("source_real").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("real_play_${entry.pack}").assertCountEquals(1)
    }

    /** The same from a track with no bank. */
    @Test
    fun control_realInstrumentsAreShownFromASynthTrack() {
        compose.setContent { PocketStudioTheme { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, real = real())) } }
        compose.onNodeWithTag("source_real").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("real_play_${entry.pack}").assertCountEquals(1)
    }

    /** The banks looked at on one track, then a Plaits track chosen: its own source is shown. */
    @Test
    fun anotherTracksOwnSourceIsShown() {
        var ui by mutableStateOf(InstrumentUi(LibraryState.Missing, null))
        compose.setContent { PocketStudioTheme { InstrumentPanel(ui) } }
        compose.onNodeWithTag("source_instruments").performScrollTo().performClick()
        compose.waitForIdle()
        ui = InstrumentUi(LibraryState.Missing, null, synthEngine = 1)
        compose.waitForIdle()
        compose.onAllNodesWithTag("plaits_model_0").assertCountEquals(1)
    }

    /** The listening button that became a stop says it. */
    @Test
    fun theStopOfAnInstrumentsPreviewSaysStop() {
        compose.setContent { PocketStudioTheme { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 3, real = real(previewing = true))) } }
        compose.waitForIdle()
        val said = compose.onNodeWithTag("real_play_${entry.pack}").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
        assertFalse("said « $said » while it stops", said == tr("Écouter"))
    }

    private fun pads(change: (DrumLane) -> DrumLane): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = change(lanes[1])
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    private fun config(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config

    /** « Tous les pads »: a pad with my own sound has its name, as on the pad itself. */
    @Test
    fun allPadsNamesAPadByItsSound() {
        val p = pads { it.copy(sample = PadSample("a.wav", "Ma voix")) }
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        val said = config("cell_1_0").getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
        assertTrue("said « $said », the pad says « ${padName(p, 1)} »", padName(p, 1) in said)
    }

    /** « Tous les pads »: a cell a triplet covers is not said empty. */
    @Test
    fun allPadsDoesNotSayATripletsCellEmpty() {
        val p = pads { it.copy(hits = mapOf(4 to Hit(1f, repeats = 3, span = 2))) }
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        assertEquals("covered", 4, p.drums.lanes[1].covering(5))
        assertFalse(config("cell_1_5").getOrNull(SemanticsProperties.StateDescription) == tr("vide"))
    }

    /** « Capturer tout le morceau ? » names the pad as the pad does. */
    @Test
    fun theCaptureQuestionNamesThePadByItsSound() {
        val p = pads { it.copy(sample = PadSample("a.wav", "Ma voix")) }
        compose.setContent {
            PocketStudioTheme { androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.verticalScroll(rememberScrollState())) { PadSoundCard(p, 1, PadSoundUi(), RhythmActions()) } }
        }
        compose.onNodeWithTag("resample_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("resample_confirm").assertExists()
        compose.onNodeWithText("« ${padName(p, 1)} »", substring = true).assertExists()
    }
}
