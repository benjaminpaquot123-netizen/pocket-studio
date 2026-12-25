package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audiotracks.AudioTracksActions
import com.pocketstudio.app.audiotracks.AudioTracksScreen
import com.pocketstudio.app.audiotracks.AudioTracksUi
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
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
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.File
import java.time.Duration

/** The phone's library, as far as « Recaler » asks for it: it is there, and gives the length asked (the sound itself is the engine's tests' matter). */
@Implements(NativeEngine::class)
class StretchingEngine {
    @Implementation
    fun isNative(): Boolean = true

    @Implementation
    fun stretchPcm(data: FloatArray, channels: Int, outFrames: Long, sampleRate: Int): FloatArray {
        val frames = data.size / channels
        return FloatArray((outFrames * channels).toInt()) { i ->
            data[(i / channels * frames.toLong() / outFrames).toInt() * channels + i % channels]
        }
    }
}

/**
 * Lot C18T-74, sent back: over a loop stretched to the song's tempo, « Refaire » asked for « Recaler sur
 * le tempo », which was neither shown nor working. On the real screen and the real model view.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp", shadows = [StretchingEngine::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine"])
class C18t74RealignTest {
    @get:Rule(order = 0)
    val pristine = BenchPristineRule()
    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() { NativeEngine.sink = null }

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 25_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(3)
        }
    }

    /** « Pistes audio » of a song at [tempo], with [clip] on its track (a file of [seconds]). */
    private fun open(clip: AudioClip, seconds: Double, tempo: Double = 120.0): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "recale-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, Project(name = id, tempoBpm = tempo, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip.copy(seconds = seconds)))))
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, "a.wav"),
            Pcm(FloatArray((seconds * 48_000).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.25f }, 1, 48_000))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil({ "never opened" }) { vm.project.value.name == id && vm.padSamples.native("a.wav") != null }
        compose.setContent {
            val p by vm.project.collectAsState()
            PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) {
                AudioTracksScreen(AudioTracksUi(p.audioTracks, tempoBpm = p.tempoBpm), AudioTracksActions(realign = vm::realignTake, punch = vm::recordPunch))
            } }
        }
        compose.waitForIdle()
        return vm
    }

    private fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!
    private fun shows(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    /** « Refaire » asks for « Recaler », which is touched. The clip once the tempo is right. */
    private fun realigned(vm: RhythmViewModel): AudioClip {
        compose.onNodeWithTag("audio_punch_0").performScrollTo().assertIsNotEnabled()
        assertTrue("« Refaire » says why it is off", shows("Recale d'abord la prise"))
        compose.onNodeWithTag("audio_realign_0").performScrollTo().performClick()
        waitUntil({ "never realigned: ${vm.sampleTask.value}" }) { clip(vm).file != "a.wav" }
        compose.waitForIdle()
        return clip(vm)
    }

    /** Two bars made at [bpm] that follow the tempo, 40 ms late. */
    private fun loop(bpm: Double) = AudioClip("a.wav", "Boucle", loopSteps = 32, offsetMs = 40f, bpm = bpm, fit = true, scene = 0)

    @Test
    fun aStretchedLoopIsRealignedThenTakesAPassage() {
        val vm = open(loop(100.0), 4.8)
        val now = realigned(vm)
        assertEquals("at the song's tempo", 120.0, now.bpm, 1e-9)
        assertEquals("as long as it was heard", 4.0, now.seconds, 0.001)
        assertEquals("heard where it was: its offset was never stretched", 40f, now.offsetMs, 0.01f)
        assertTrue("it still follows the tempo", now.follows)
        compose.onNodeWithTag("audio_punch_0").performScrollTo().assertIsEnabled().performClick()
        assertNotNull("the passage records: ${vm.notice.value}", vm.audioRecording.value)
        waitUntil({ "the passage never placed: ${vm.notice.value}" }) { !vm.takeSaving.value && clip(vm).file != now.file }
        val track = vm.project.value.audioTracks[0]
        assertEquals("the loop is kept in the takes", now, track.previous)
        assertEquals("the passage went into the loop, not to « Prises »", now.seconds, track.clip!!.seconds, 0.05)
    }

    /** 209 454.5 samples at 110: rounded up, two bars counted 33 steps, and a loop played once per part fell silent every other pass. */
    @Test
    fun aLoopRealignedKeepsItsWholeBars() {
        val vm = open(loop(100.0).copy(once = true), 4.8, tempo = 110.0)
        assertEquals("two bars before", 32, clip(vm).steps(110.0))
        val now = realigned(vm)
        assertEquals("two bars after", 32, now.steps(110.0))
        assertEquals("heard at each pass of its part", 32, now.engineLoopSteps(32, 110.0))
    }

    /** Under half a BPM of difference it is stretched too, and « Refaire » asks the same. */
    @Test
    fun aLoopStretchedByLittleIsRealignedToo() {
        val vm = open(loop(119.8), 4.0)
        assertEquals(120.0, realigned(vm).bpm, 1e-9)
        compose.onNodeWithTag("audio_punch_0").performScrollTo().assertIsEnabled()
    }

    /** C18-rythme-22 stays: only the button comes back, the loop is not said off the beat. */
    @Test
    fun aStretchedLoopIsStillNotSaidOffTheTempo() {
        open(loop(100.0), 4.8)
        compose.onNodeWithTag("audio_realign_0").performScrollTo()
        assertTrue("not said off the beat", !shows("elle ne tombe plus pile sur le temps"))
    }

    @Test
    fun control_aTakeOffTheTempoIsRealignedAsBefore() {
        val now = realigned(open(loop(100.0).copy(fit = false), 4.8))
        assertEquals(120.0, now.bpm, 1e-9)
        assertEquals(4.0, now.seconds, 0.001)
        assertEquals("a take's offset is the file's", 40f * 100f / 120f, now.offsetMs, 0.01f)
    }

    @Test
    fun control_aLoopAtTheTempoHasNothingToRealign() {
        open(loop(120.0), 4.0)
        compose.onNodeWithTag("audio_punch_0").performScrollTo().assertIsEnabled()
        assertTrue(!shows("Recaler sur le tempo"))
    }
}
