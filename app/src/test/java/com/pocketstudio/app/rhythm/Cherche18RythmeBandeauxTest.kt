package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: messages that outlive what they speak of. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeBandeauxTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun open(p: Project): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18-notes-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun until(what: String, ready: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ready()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun tone(seconds: Double) = Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    /** An empty project at 120 whose first loop, at 113, has just set the tempo: the banner shows. */
    private fun loopSetTheTempo(): RhythmViewModel {
        val vm = open(Project(name = "Vide"))
        assertTrue(vm.placeOnLivePad(0, tone(8 * 60.0 / 113), "Boucle", known = 113.0))
        until("the loop never reached the pad") { vm.project.value.live.clips[0] != null }
        assertNotNull("no banner", vm.tempoSet.value)
        assertEquals(113.0, vm.project.value.tempoBpm, 0.0)
        return vm
    }

    @Test
    fun control_theBannerGivesTheTempoBeforeBack() {
        val vm = loopSetTheTempo()
        vm.undoTempoSet()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
    }

    @Test
    fun aTempoChosenSinceIsNotTakenAwayByTheBanner() {
        val vm = loopSetTheTempo()
        vm.beginTempoSheet()
        vm.setSheetTempo(100.0)
        assertEquals(100.0, vm.project.value.tempoBpm, 0.0)
        vm.undoTempoSet()
        assertEquals("the tempo chosen by hand after the banner", 100.0, vm.project.value.tempoBpm, 0.0)
    }

    /** Pad 1 has its own sound; a file that cannot be read has just been refused. Pro. */
    private fun refused(): Pair<RhythmViewModel, String> {
        val p = Project().let { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("a.wav", "Klaxon")) else l })) }
        val vm = open(p)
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
        if (compose.onAllNodesWithTag("remove_sample").fetchSemanticsNodes().isEmpty()) {
            compose.onNodeWithTag("edit_sample").performScrollTo().performClick()
            compose.waitForIdle()
        }
        return vm to message
    }

    private fun shown(message: String) = compose.onAllNodesWithText(message).fetchSemanticsNodes().size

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
}
