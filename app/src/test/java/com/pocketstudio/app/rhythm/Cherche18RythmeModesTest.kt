package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: what the Mode Pro leaves behind in the Mode simple. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeModesTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        NativeEngine.sink = null
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "modes-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20); Thread.sleep(5)
        }
        vm.engineStarted()
        return vm
    }

    /** The drums' fader moved while playing; [armed]: « Enregistrer » of the curves was left on in the Mode Pro. */
    private fun curvesAfterAFader(armed: Boolean, simple: Boolean): Int {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        val vm = open(Project(tempoBpm = 100.0))
        if (armed) vm.toggleAutomationRecord()
        SettingsStore.update(app) { it.copy(simpleMode = simple) }
        pass(200)
        vm.togglePlay()
        pass(800)
        vm.setChannelVolume(0, 0.3f)
        val curves = vm.project.value.automation.size
        vm.togglePlay()
        pass(50)
        return curves
    }

    @Test
    fun control_theModeProRecordsTheFader() = assertEquals(1, curvesAfterAFader(armed = true, simple = false))

    @Test
    fun control_theModeSimpleRecordsNothingByItself() = assertEquals(0, curvesAfterAFader(armed = false, simple = true))

    @Test
    fun theModeSimpleDoesNotRecordCurvesItCannotShow() = assertEquals(0, curvesAfterAFader(armed = true, simple = true))

    /** A new sound put on the synth, frozen or not; what is said. */
    private fun saidOfANewSound(frozen: Boolean): String {
        val base = Project(song = listOf(SongPart(0))).addTrack("Lead")!!
        val id = base.tracks.last().id
        val p = base.withTrack(base.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 24, 60)))))
        val vm = open(if (frozen) Freeze.frozen(p, id, "a.wav", 4.0, "❄ Lead")!! else p)
        vm.selectTrack(id)
        vm.applySynthPreset(SynthPatch().with(0, 0.9f), name = "Essai")
        pass(100)
        return listOfNotNull(vm.done.value?.toString(), vm.notice.value?.toString()).joinToString()
    }

    @Test
    fun control_aNewSoundIsSaid() = assertTrue(saidOfANewSound(false).contains("Essai"))

    @Test
    fun aNewSoundOnAFrozenTrackSaysTheSongKeepsTheOldOne() = saidOfANewSound(true).let { assertTrue("said: « $it »", it.lowercase().contains("gel")) }
}
