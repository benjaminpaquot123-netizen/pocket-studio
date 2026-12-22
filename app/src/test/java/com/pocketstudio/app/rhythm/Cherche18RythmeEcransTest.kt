package com.pocketstudio.app.rhythm

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.pinch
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
import com.pocketstudio.model.StudioDrums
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

    /** Where in the sound the last touch of the wave fell. */
    private var touchedAt = -1f

    /** « Découper » on two halves, the wave pinched [times] times around its middle, then touched at [x] of its width. */
    private fun cutsAfterATouch(times: Int, x: Float): List<Float> {
        val project = Project(drums = DrumPattern().withSample(0, PadSample("b.wav", "Boucle")))
        val info = SampleInfo(2.0, FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f })
        var cuts by mutableStateOf(listOf(0f, 0.5f))
        touchedAt = -1f
        compose.setContent {
            PocketStudioTheme {
                PadSoundCard(project, 0, PadSoundUi(mapOf("b.wav" to info), slicer = SlicerUi("b.wav", markers = cuts)),
                    RhythmActions(toggleSliceMarker = { touchedAt = it; cuts = Slicer.toggle(cuts, it) }))
            }
        }
        repeat(times) {
            compose.onNodeWithTag("slicer_wave").performTouchInput {
                pinch(Offset(centerX - 40f, centerY), Offset(20f, centerY), Offset(centerX + 40f, centerY), Offset(right - 20f, centerY))
            }
            compose.waitForIdle()
        }
        compose.onNodeWithTag("slicer_wave").performTouchInput { click(Offset(width * x, centerY)) }
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        return cuts
    }

    /** Zoomed on a cut, a touch a quarter of the screen beside it adds a cut there: the first one stays. */
    @Test
    fun zoomedInATouchBesideACutKeepsIt() {
        val cuts = cutsAfterATouch(times = 6, x = 0.75f)
        assertTrue("zoomed: $touchedAt", touchedAt > 0.5f && touchedAt < 0.6f)
        assertTrue("touched at $touchedAt, the cut a quarter of the screen away is gone: $cuts", 0.5f in cuts)
    }

    /** The same place of the wave, not zoomed. */
    @Test
    fun control_aTouchBesideACutAddsOne() {
        val cuts = cutsAfterATouch(times = 0, x = 0.75f)
        assertTrue("$cuts", 0.5f in cuts && cuts.size == 3)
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

    private var now by mutableStateOf(4)

    /** Two bars playing, « Suivre » on, a hit on the first step of each. */
    private fun twoBarsPlaying() {
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(0 to Hit(), 16 to Hit())) else DrumLane() }
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(drums = DrumPattern(steps = 32, lanes = lanes)), transport = TransportUi(playing = true, selectedPad = 0),
                    live = { LiveUi(currentStep = now) }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /** A hit's settings opened while the music plays stay open when the playhead enters the next bar. */
    @Test
    fun aHitsSettingsStayOpenWhileTheMusicPlays() {
        twoBarsPlaying()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals("the sheet opens", 1, count("roll_menu"))
        now = 20
        compose.waitForIdle()
        assertEquals("the sheet closed by itself", 1, count("roll_menu"))
    }

    /** « Force »: the bar touched stays under the finger, as with the other tools. */
    @Test
    fun theForceToolHoldsTheBarTouched() {
        twoBarsPlaying()
        compose.onNodeWithText(tr("Force")).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { click() }
        now = 20
        compose.waitForIdle()
        assertEquals("the page turned under the finger", 1, count("step_0"))
    }

    /** An ordinary touch on a cell holds its bar. */
    @Test
    fun control_aCellTouchedHoldsItsBar() {
        twoBarsPlaying()
        compose.onNodeWithTag("step_0").performScrollTo().performTouchInput { click() }
        now = 20
        compose.waitForIdle()
        assertEquals(1, count("step_0"))
    }

    private fun padSound(project: Project, lane: Int, slicer: SlicerUi? = null) = compose.setContent {
        PocketStudioTheme {
            PadSoundCard(project, lane, PadSoundUi(mapOf("b.wav" to SampleInfo(2.0, FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f })), slicer = slicer), RhythmActions())
        }
    }

    /** « Découper » on the last pad with eight slices drawn: never « one slice, add cuts ». */
    @Test
    fun slicingTheLastPadDoesNotAskForMoreCuts() {
        val last = DrumPattern.PAD_COUNT - 1
        padSound(Project(drums = DrumPattern().withSample(last, PadSample("b.wav", "Boucle"))), last,
            SlicerUi("b.wav", markers = Slicer.grid(8), mode = SliceMode.Grid))
        compose.onNodeWithText(tr("Une seule tranche : ajoute des coupes.")).assertDoesNotExist()
    }

    /** « Revenir au son … » names the sound that comes back. */
    @Test
    fun goingBackNamesTheSoundThatComesBack() {
        val kit = StudioDrums.with808Kit(Project(), "trap")!!
        val lane = kit.padVoices.keys.first { padName(kit, it) != tr(DrumKitInfo.names[it]) }
        padSound(kit.copy(drums = kit.drums.withSample(lane, PadSample("b.wav", "Ma voix"))), lane)
        val said = compose.onNodeWithTag("remove_sample").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
        assertEquals(tr("Revenir au son %s", padName(kit, lane)), said)
    }

    /** The bright pixels of « Tous les pads » with the playhead at [step]. */
    private fun allPadsPixels(p: Project, step: Int): IntArray {
        shownStep = step
        compose.waitForIdle()
        val b = compose.onNodeWithTag("cell_1_8").captureToImage().asAndroidBitmap().copy(android.graphics.Bitmap.Config.ARGB_8888, false)
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }

    private var shownStep by mutableStateOf(-1)

    private fun lights(p: Project): Boolean {
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, shownStep, RhythmActions()) } }
        val dark = allPadsPixels(p, -1)
        return !dark.contentEquals(allPadsPixels(p, 8))
    }

    /** « Tous les pads »: a cell past a pad's own 6-step loop never sounds, so it never lights. */
    @Test
    fun allPadsDoesNotLightACellPastThePadsOwnLoop() {
        assertFalse(lights(pads { it.copy(hits = mapOf(8 to Hit(1f)), length = 6) }))
    }

    /** Control: the same hit on a pad of the full length lights. */
    @Test
    fun control_allPadsLightsTheCellThatSounds() {
        assertTrue(lights(pads { it.copy(hits = mapOf(8 to Hit(1f))) }))
    }

    /** « Vidéo pour les réseaux » stays while the video is being made, whatever the swipe (its own comment says so). */
    @Test
    fun theVideoSheetStaysWhileTheVideoIsMade() {
        compose.setContent {
            PocketStudioTheme {
                com.pocketstudio.app.export.video.VideoSheet(
                    com.pocketstudio.app.export.video.VideoSheetUi("Drop", 20.0, run = com.pocketstudio.app.export.video.VideoExportUi(running = true)),
                    com.pocketstudio.app.export.video.VideoSheetActions(),
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("video_sheet").assertIsDisplayed()
        compose.onNodeWithTag("video_sheet").performTouchInput { swipeDown(startY = 5f, endY = height * 3f, durationMillis = 120) }
        compose.waitForIdle()
        compose.onNodeWithTag("video_sheet").assertIsDisplayed()
    }
}
