package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** Lot C18T-64: the pad's card and its sheet (C18-rythme-363, 230, 56, 232, 59, 70, 71, 185, 315, 346, 463). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t64FicheDuPadTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        TutoHints.reset()
        NativeEngine.sink = null
    }

    private fun screen(project: Project, lane: Int = 0, actions: RhythmActions = RhythmActions(), simple: Boolean = false) = compose.setContent {
        PocketStudioTheme {
            RhythmScreen(project = project, transport = TransportUi(playing = false, selectedPad = lane), live = { LiveUi() }, canUndo = false, canRedo = false,
                actions = actions, simple = simple)
        }
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun shown(text: String) = compose.onAllNodes(SemanticsMatcher("« $text »") { n ->
        n.config.getOrNull(SemanticsProperties.Text)?.any { text in it.text } == true
    }).fetchSemanticsNodes().size

    // --- C18-rythme-363: « Hauteur » on the 808 ---

    private val refusal = tr("Hauteur : seulement pour un son importé, enregistré ou généré (pas pour les sons synthétisés).")

    /** The pad [lane] of a « Trap (808) » kit, one hit, « Hauteur » then the hit touched. */
    private fun pitchOf(lane: Int, actions: RhythmActions = RhythmActions()) {
        val kit = StudioDrums.with808Kit(Project(), "trap")!!
        screen(kit.copy(drums = kit.drums.copy(lanes = kit.drums.lanes.mapIndexed { i, l -> l.copy(hits = if (i == lane) mapOf(0 to Hit(0.8f, pitch = 3)) else emptyMap()) })), lane, actions)
        compose.onNodeWithTag("pitch_tool").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theNoteOfAn808HitCanBeSet() {
        val set = mutableListOf<Pair<Int, Int>>()
        pitchOf(StudioDrums.LANE_808, RhythmActions(setHitPitch = { step, pitch -> set += step to pitch }))
        compose.onAllNodesWithText(refusal).assertCountEquals(0)
        compose.onAllNodesWithText(tr("Hauteur du coup %d", 1)).assertCountEquals(1)
        // The slider of the hit, the only one at 3: moved, it asks for that note on that hit.
        compose.onNode(SemanticsMatcher("the hit's pitch") { it.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)?.let { b -> b.range == -12f..12f && b.current == 3f } == true })
            .performSemanticsAction(SemanticsActions.SetProgress) { it(7f) }
        assertEquals(listOf(0 to 7), set)
    }

    /** A built-in snare has no pitch: the screen says so. */
    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun control_aBuiltInSnareSaysItHasNoPitch() {
        pitchOf(4)
        compose.onAllNodesWithText(refusal).assertCountEquals(1)
    }

    // --- C18-rythme-230: « Arrêter » while the microphone records ---

    private fun sampled(): Project = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("a.wav", "Klaxon")) else l }))
    }

    private var slicer by mutableStateOf<SlicerUi?>(null)

    /** Pad 1's card while the microphone records; « Découper en tranches » opens the slicer, as in the app. */
    private fun recording(simple: Boolean = false) {
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = sampled(), transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(openSlicer = { slicer = SlicerUi("a.wav") }), simple = simple,
                    padSound = PadSoundUi(info = mapOf("a.wav" to SampleInfo(1.0, FloatArray(256) { 0.3f })), task = SampleTask.Recording(1f, 0.5f), slicer = slicer))
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun control_aTakeCanBeStopped() {
        recording()
        compose.onNodeWithTag("edit_sample").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, count("record_stop"))
    }

    @Test
    fun aTakeCanBeStoppedWhateverIsOpened() {
        recording()
        compose.onNodeWithTag("edit_sample").performScrollTo().performClick()
        compose.waitForIdle()
        runCatching { compose.onNodeWithTag("open_slicer").assertIsNotEnabled() }.onFailure {
            compose.onNodeWithTag("open_slicer").performScrollTo().performClick()
        }
        compose.waitForIdle()
        assertEquals("« Arrêter » while the microphone records", 1, count("record_stop"))
    }

    /** The slicer already open when the take starts. */
    @Test
    fun aTakeCanBeStoppedOverTheSlicer() {
        slicer = SlicerUi("a.wav")
        recording()
        assertEquals(1, count("record_stop"))
    }

    /** The mode changed during the take: the Mode simple's short card has it too. */
    @Test
    fun aTakeCanBeStoppedInTheSimpleMode() {
        recording(simple = true)
        assertEquals(1, count("record_stop"))
    }

    // --- C18-rythme-56, 59, 71: the pad's names ---

    private fun ownSound(): Project {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[1] = lanes[1].copy(sample = PadSample("a.wav", "Ma voix"))
        return Project(drums = DrumPattern(steps = 16, lanes = lanes))
    }

    /** « Tous les pads »: a pad with my own sound has its name, as on the pad itself. */
    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun allPadsNamesAPadByItsSound() {
        val p = ownSound()
        compose.setContent { PocketStudioTheme { AllPadsGrid(p, 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        val said = compose.onNodeWithTag("cell_1_0").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
        assertTrue("said « $said », the pad says « ${padName(p, 1)} »", padName(p, 1) in said)
    }

    /** « Capturer tout le morceau ? » names the pad as the pad does. */
    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theCaptureQuestionNamesThePadByItsSound() {
        val p = ownSound()
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { PadSoundCard(p, 1, PadSoundUi(), RhythmActions()) } } }
        compose.onNodeWithTag("resample_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("resample_confirm").assertExists()
        compose.onNodeWithText("« ${padName(p, 1)} »", substring = true).assertExists()
    }

    private fun padSound(project: Project, lane: Int, slicer: SlicerUi? = null, simple: Boolean = false) = compose.setContent {
        PocketStudioTheme {
            PadSoundCard(project, lane, PadSoundUi(mapOf("b.wav" to SampleInfo(2.0, FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f })), slicer = slicer), RhythmActions(), simple)
        }
    }

    private fun goingBack(simple: Boolean) {
        val kit = StudioDrums.with808Kit(Project(), "trap")!!
        val lane = kit.padVoices.keys.first { padName(kit, it) != tr(DrumKitInfo.names[it]) }
        padSound(kit.copy(drums = kit.drums.withSample(lane, PadSample("b.wav", "Ma voix"))), lane, simple = simple)
        val said = compose.onNodeWithTag("remove_sample").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
        assertEquals(tr("Revenir au son %s", padName(kit, lane)), said)
    }

    /** « Revenir au son … » names the sound that comes back. */
    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun goingBackNamesTheSoundThatComesBack() = goingBack(simple = false)

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun goingBackNamesTheSoundThatComesBackInTheSimpleMode() = goingBack(simple = true)

    // --- C18-rythme-70: slicing on the last pad ---

    private fun slicing(lane: Int, markers: List<Float>) = padSound(Project(drums = DrumPattern().withSample(lane, PadSample("b.wav", "Boucle"))), lane,
        SlicerUi("b.wav", markers = markers, mode = SliceMode.Grid))

    private val noPadLeft = "C'est le dernier pad : il n'y en a plus après lui pour les autres tranches. Mets ce son sur un autre pad pour le découper."

    /** « Découper » on the last pad with eight slices drawn: never « one slice, add cuts », but the true reason. */
    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun slicingTheLastPadDoesNotAskForMoreCuts() {
        slicing(DrumPattern.PAD_COUNT - 1, Slicer.grid(8))
        compose.onNodeWithText(tr("Une seule tranche : ajoute des coupes.")).assertDoesNotExist()
        compose.onNodeWithText(noPadLeft).assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun control_oneSliceAsksForCuts() {
        slicing(DrumPattern.PAD_COUNT - 1, Slicer.grid(8).take(1))
        compose.onNodeWithText(tr("Une seule tranche : ajoute des coupes.")).assertExists()
    }

    // --- C18-rythme-232: the sheet's pad ---

    private var pad by mutableStateOf(0)
    private var changed = -1

    /** Pad 6's sheet; a sound picked there lands on the pad selected, as `placeOnPad` does. */
    private fun sheet(): StateRestorationTester = StateRestorationTester(compose).also { t ->
        var asked by mutableStateOf<Int?>(5)
        t.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(), transport = TransportUi(selectedPad = pad), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(selectPad = { pad = it }, padSounds = { listOf("Un", "Deux") }, pickPadSound = { _, _ -> changed = pad },
                        openLibrary = { changed = pad }),
                    openPad = asked, padOpened = { asked = null })
            }
        }
        compose.waitForIdle()
    }

    /** Android closed the app: the sheet comes back, the selected pad starts again at the first. */
    private fun broughtBack() {
        val t = sheet()
        pad = 0
        t.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
    }

    @Test
    fun control_aSoundPickedOnAPadsSheetGoesToThatPad() {
        sheet()
        compose.onNodeWithTag("pad_sound_1").performScrollTo().performClick()
        assertEquals(5, changed)
    }

    @Test
    fun aSheetBroughtBackStillChangesItsPad() {
        broughtBack()
        compose.onNodeWithTag("pad_sound_1").performScrollTo().performClick()
        assertEquals("the pad whose sheet is open", 5, changed)
    }

    /** « Plus de sons »: the library is opened for the sheet's pad too. */
    @Test
    fun aSheetBroughtBackOpensTheLibraryForItsPad() {
        broughtBack()
        compose.onNodeWithTag("pad_sound_more").performScrollTo().performClick()
        assertEquals("the pad whose sheet is open", 5, changed)
    }

    // --- C18-rythme-185: the sounds read while the sheet is open ---

    /** The sheet opened before the sounds are read, then the sounds arrive. */
    private fun tilesAfterTheRead(before: List<String>): Int {
        var sounds by mutableStateOf(before)
        compose.setContent {
            PocketStudioTheme {
                val now = sounds
                RhythmScreen(
                    project = Project(), transport = TransportUi(playing = false, selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(padSounds = { now }), openPad = 0,
                )
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { sounds = listOf("Kick", "Kick 2", "Kick 3") }
        compose.waitForIdle()
        return (0 until 3).count { count("pad_sound_$it") > 0 }
    }

    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun theOpenSheetShowsTheSoundsOnceRead() = assertEquals(3, tilesAfterTheRead(listOf("Kick")))

    /** As in the app: the same action all along, that reads the list of the packs where it is kept. */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun theOpenSheetShowsTheSoundsOnceReadBehindTheSameAction() {
        val sounds = mutableStateOf(listOf("Kick"))
        screen(Project(), actions = RhythmActions(padSounds = { sounds.value }))
        compose.onNodeWithTag("pad_settings").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, (0 until 3).count { count("pad_sound_$it") > 0 })
        compose.runOnIdle { sounds.value = listOf("Kick", "Kick 2", "Kick 3") }
        compose.waitForIdle()
        assertEquals(3, (0 until 3).count { count("pad_sound_$it") > 0 })
    }

    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun control_theOpenSheetShowsTheSoundsAlreadyRead() = assertEquals(3, tilesAfterTheRead(listOf("Kick", "Kick 2", "Kick 3")))

    // --- C18-rythme-315: the refusal of a file ---

    private fun until(what: String, ready: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ready()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    /** Pad 1 has its own sound; a file that cannot be read has just been refused. Pro. */
    private fun refused(): Pair<RhythmViewModel, String> {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18t64-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, sampled().sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.selectPad(0)
        vm.importSample(Uri.fromFile(File(app.cacheDir, "nothing.wav").apply { writeText("not a sound") }))
        until("no error: ${vm.sampleTask.value}") { vm.sampleTask.value is SampleTask.Failed }
        val message = (vm.sampleTask.value as SampleTask.Failed).message
        compose.setContent {
            PocketStudioTheme {
                val project by vm.project.collectAsState()
                val task by vm.sampleTask.collectAsState()
                RhythmScreen(project = project, transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(removeSample = vm::removeSample, dismissSampleError = vm::dismissSampleError),
                    padSound = PadSoundUi(info = mapOf("a.wav" to SampleInfo(1.0, FloatArray(256) { 0.3f })), task = task))
            }
        }
        compose.waitForIdle()
        return vm to message
    }

    @Test
    fun control_theRefusalIsShownAndTheMicrophoneClearsIt() {
        val (_, message) = refused()
        assertEquals(1, shown(message))
        compose.onAllNodesWithText("Micro", substring = true)[0].performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(0, shown(message))
    }

    @Test
    fun theRefusalGoesWithTheReturnToTheKitsSound() {
        val (vm, message) = refused()
        assertEquals(1, shown(message))
        compose.onNodeWithTag("remove_sample").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(null, vm.project.value.drums.lanes[0].sample)
        assertEquals("the refusal of a file is still in red on the kit's sound", 0, shown(message))
    }

    // --- C18-rythme-346: « Relâche » of a looping pad ---

    /** How many « Attaque » and « Relâche » the envelope of a pad shows. */
    private fun envelope(loop: Boolean): Pair<Int, Int> {
        val info = SampleInfo(0.1, PadSamples.peaks(Pcm(FloatArray(4800) { i -> kotlin.math.sin(i * 0.05).toFloat() }, 1, 48000)))
        val project = Project(drums = DrumPattern().withSample(0, PadSample("k.wav", "Son essai", loop = loop)))
        compose.setContent { PocketStudioTheme { Column { PadSoundCard(project, 0, PadSoundUi(mapOf("k.wav" to info)), RhythmActions()) } } }
        compose.onNodeWithTag("edit_sample").performClick()
        compose.onNodeWithText("Enveloppe, volume, groupe d'étouffement").performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithText("Attaque").fetchSemanticsNodes().size to compose.onAllNodesWithText("Relâche").fetchSemanticsNodes().size
    }

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun control_aSoundPlayedOnceHasBoth() = assertEquals(1 to 1, envelope(loop = false))

    @Test
    @Config(qualifiers = "w400dp-h3000dp")
    fun aLoopingSoundOffersNoSilentRelease() = assertEquals(1 to 0, envelope(loop = true))

    // --- C18-rythme-463: a pad's own loop of one step ---

    private fun looping(length: Int) =
        screen(Project(drums = DrumPattern(steps = 16, lanes = DrumPattern().lanes.indices.map { if (it == 0) DrumLane(hits = mapOf(0 to Hit()), length = length) else DrumLane() })))

    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun aPadThatLoopsOnOneStepIsSaidInCorrectFrench() {
        looping(1)
        assertEquals("« 1 pas » beside − and +", 1, shown("Ce pad boucle sur"))
        assertEquals("« tous les 1 pas »", 0, shown("tous les 1 pas"))
        assertEquals("« à chaque pas »", 1, shown("à chaque pas"))
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun control_aPadThatLoopsOnThreeStepsSaysSo() {
        looping(3)
        assertEquals(1, shown("tous les 3 pas"))
    }
}
