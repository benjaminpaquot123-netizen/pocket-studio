package com.pocketstudio.app.instruments

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.app.instruments.RealInstrumentItem
import com.pocketstudio.app.instruments.RealInstrumentsUi
import com.pocketstudio.app.instruments.RealState
import com.pocketstudio.app.synth.SynthActions
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.app.synth.TracksUi
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.app.rhythm.LibraryState
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import com.pocketstudio.engine.Preset
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-75 (C18-rythme-53, 54, 218): the instrument panel shows what is touched, then the shown track's own source and family. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t75InstrumentPanelTest {
    @get:Rule
    val compose = createComposeRule()

    private val entry get() = MultiInstruments.KNOWN.first()

    private fun real() = RealInstrumentsUi(listOf(RealInstrumentItem(entry, RealState.Ready())))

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

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    private var current by mutableStateOf(InstrumentChoice(0, 0, "Piano", "generaluser"))

    private fun library() {
        val presets = listOf(Preset(0, 0, 0, "Piano"), Preset(1, 0, 40, "Violon"))
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { InstrumentPanel(InstrumentUi(LibraryState.Ready(presets), current)) } } }
        compose.waitForIdle()
    }

    @Test
    fun control_theListOpensOnTheTracksOwnFamily() {
        current = InstrumentChoice(0, 40, "Violon", "generaluser")
        library()
        assertEquals(1, count("preset_0_40"))
    }

    @Test
    fun theListShowsTheInstrumentOfTheTrackShown() {
        library()
        assertEquals(1, count("preset_0_0"))
        current = InstrumentChoice(0, 40, "Violon", "generaluser")
        compose.waitForIdle()
        assertEquals("the other track's violin is not in the list shown", 1, count("preset_0_40"))
    }

    /** One source only is marked while the real instruments are looked at, and the banks come back at a touch. */
    @Test
    fun oneSourceIsMarkedAndTheBanksComeBack() {
        val ui = InstrumentUi(LibraryState.Missing, InstrumentChoice(0, 0, "Piano", "generaluser"), real = real())
        compose.setContent { PocketStudioTheme { InstrumentPanel(ui) } }
        compose.onNodeWithTag("source_real").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("source_real").assertIsSelected()
        compose.onNodeWithTag("source_instruments").assertIsNotSelected()
        assertEquals("the banks are put away", 0, count("download_library"))
        compose.onNodeWithTag("source_instruments").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, count("download_library"))
        assertEquals(0, count("real_play_${entry.pack}"))
    }

    /** Two tracks on the same synth: the banks looked at on the first do not stay open on the second (the real screen). */
    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun anotherTrackOnTheSameEngineShowsItsOwnSource() {
        var selected by mutableStateOf(1)
        val tracks = listOf(InstrumentTrack(1, "A"), InstrumentTrack(2, "B"))
        compose.setContent {
            PocketStudioTheme { SynthScreen(Project().synth, 4, SynthActions(), instrument = InstrumentUi(LibraryState.Missing, null), tracks = TracksUi(tracks, selected)) }
        }
        compose.onNodeWithTag("source_instruments").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, count("download_library"))
        selected = 2
        compose.waitForIdle()
        assertEquals("the banks of the track before are still open", 0, count("download_library"))
        compose.onNodeWithTag("source_instruments").assertIsNotSelected()
    }

    /** An instrument chosen in the banks, on the same track: the list stays open on it. */
    @Test
    fun choosingAnInstrumentKeepsTheListOpen() {
        var chosen by mutableStateOf<InstrumentChoice?>(null)
        val presets = listOf(Preset(0, 0, 0, "Piano"), Preset(1, 0, 40, "Violon"))
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { InstrumentPanel(InstrumentUi(LibraryState.Ready(presets), chosen, select = { chosen = it }), 1) } }
        }
        compose.onNodeWithTag("source_instruments").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("preset_0_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(0, chosen?.program)
        assertEquals(1, count("preset_0_0"))
        compose.onNodeWithTag("source_instruments").assertIsSelected()
    }
}
