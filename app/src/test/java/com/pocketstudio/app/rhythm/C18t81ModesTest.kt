package com.pocketstudio.app.rhythm

import com.pocketstudio.model.MultiPatch
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.InstrumentTrack
import org.junit.Assert.assertEquals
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-81 (298): a new sound on a frozen track. The `control_` tests were green before the correction. */
@RunWith(RobolectricTestRunner::class)
class C18t81ModesTest {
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
    fun aNewSoundOnAFrozenTrackIsRefusedAndSaid() = saidOfANewSound(true).let {
        assertTrue("said: « $it »", it.contains("Dégeler"))
        assertFalse("a new sound announced: « $it »", it.contains("Essai"))
    }

    /** Every other way to change a track's sound: refused in the same words, the project left as it was. */
    @Test
    fun everyWayToANewSoundIsRefusedOnAFrozenTrack() {
        val base = Project(song = listOf(SongPart(0))).addTrack("Lead")!!
        val id = base.tracks.last().id
        val p = base.withTrack(base.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 24, 60)))))
        val vm = open(Freeze.frozen(p, id, "a.wav", 4.0, "❄ Lead")!!)
        vm.selectTrack(id)
        val doors = mapOf<String, (RhythmViewModel) -> Unit>(
            "engine" to { it.selectSynthEngine(InstrumentTrack.ENGINE_PLAITS) },
            "synth knob" to { it.setSynthParam(0, 0.9f) },
            "model" to { it.setPlaitsModel(5) },
            "model knob" to { it.setPlaitsParam(0, 0.9f) },
            "model preset" to { it.applyPlaits(PlaitsPatch(model = 5), "Essai") },
            "808" to { it.use808(id) },
            "multi" to { it.useMultiInstrument("pack-x", "Piano", "Piano", id) },
            "layer" to { it.addLayer(id, LayerSound.multi(MultiPatch("pack-l", "Piano"))) },
        )
        for ((name, door) in doors) {
            pass(100)
            vm.dismissNotice()
            val before = vm.project.value
            door(vm)
            assertTrue("$name said: « ${vm.notice.value} »", vm.notice.value.orEmpty().contains("Dégeler"))
            assertEquals(name, before, vm.project.value)
        }
    }
}
