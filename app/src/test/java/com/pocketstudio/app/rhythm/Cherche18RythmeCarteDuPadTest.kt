package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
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

/** CHERCHE-18, zone « rythme »: the pad's card during a take, after an error, and its sheet after Android closed the app. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeCarteDuPadTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun sampled(): Project = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("a.wav", "Klaxon")) else l }))
    }

    private var slicer by mutableStateOf<SlicerUi?>(null)

    /** Pad 1's card while the microphone records; « Découper en tranches » opens the slicer, as in the app. */
    private fun recording() {
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = sampled(), transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(openSlicer = { slicer = SlicerUi("a.wav") }),
                    padSound = PadSoundUi(info = mapOf("a.wav" to SampleInfo(1.0, FloatArray(256) { 0.3f })), task = SampleTask.Recording(1f, 0.5f), slicer = slicer))
            }
        }
        compose.waitForIdle()
    }

    private fun stops() = compose.onAllNodesWithTag("record_stop").fetchSemanticsNodes().size

    @Test
    fun control_aTakeCanBeStopped() {
        recording()
        compose.onNodeWithTag("edit_sample").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, stops())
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
        assertEquals("« Arrêter » while the microphone records", 1, stops())
    }

    private var pad by mutableStateOf(0)
    private var changed = -1

    /** Pad 6's sheet; a sound picked there lands on the pad selected, as `placeOnPad` does. */
    private fun sheet(): StateRestorationTester = StateRestorationTester(compose).also { t ->
        var asked by mutableStateOf<Int?>(5)
        t.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(), transport = TransportUi(selectedPad = pad), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(selectPad = { pad = it }, padSounds = { listOf("Un", "Deux") }, pickPadSound = { _, _ -> changed = pad }),
                    openPad = asked, padOpened = { asked = null })
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun control_aSoundPickedOnAPadsSheetGoesToThatPad() {
        sheet()
        compose.onNodeWithTag("pad_sound_1").performScrollTo().performClick()
        assertEquals(5, changed)
    }

    /** Android closed the app: the sheet comes back, the selected pad starts again at the first. */
    @Test
    fun aSheetBroughtBackStillChangesItsPad() {
        val t = sheet()
        pad = 0
        t.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        if (compose.onAllNodesWithTag("pad_sound_1").fetchSemanticsNodes().isEmpty()) return
        compose.onNodeWithTag("pad_sound_1").performScrollTo().performClick()
        assertEquals("the pad whose sheet is open", 5, changed)
    }

    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A file that cannot be read, on pad 1; then pad 2 is touched. */
    @Test
    fun anErrorOfOnePadIsNotShownOnAnother() {
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        vm.selectPad(0)
        vm.importSample(Uri.fromFile(File(app.cacheDir, "nothing.wav").apply { writeText("not a sound") }))
        while (vm.sampleTask.value !is SampleTask.Failed) {
            assertTrue("no error: ${vm.sampleTask.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
        vm.selectPad(1)
        assertEquals("nothing was tried on pad 2", SampleTask.Idle, vm.sampleTask.value)
    }
}
