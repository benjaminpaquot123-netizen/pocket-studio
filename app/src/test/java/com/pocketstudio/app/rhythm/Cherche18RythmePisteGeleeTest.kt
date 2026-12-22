package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: what else lands on a frozen track's sound, and a track named after its sound. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePisteGeleeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private val tone = Pcm(FloatArray(4 * 48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    /** A two-bar song at 120 BPM whose synth is frozen into « a.wav » (4 s). */
    private fun frozen(): RhythmViewModel {
        val base = Project(tempoBpm = 120.0, synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = List(2) { SongPart(0) })
        val p = Freeze.frozen(base, 0, "a.wav", 4.0, "❄ Basse")!!
        val id = "c18g-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = id))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        FloatWav.write(File(folder, "a.wav"), tone)
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        pass(300)
        assertTrue("frozen at the start", Freeze.isFrozen(vm.project.value, 0))
        return vm
    }

    private fun redone(vm: RhythmViewModel): String {
        vm.recordPunch(vm.project.value.audioTracks[0].id, 1, 1)
        assertTrue("recording: ${vm.notice.value}", vm.audioRecording.value != null)
        waitUntil({ "never landed: ${vm.notice.value}" }) { !vm.takeSaving.value && vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        pass(300)
        return vm.project.value.audioTracks[0].clip!!.file
    }

    @Test
    fun aBarRedoneOnAFrozenSoundGivesTheInstrumentBack() {
        val vm = frozen()
        redone(vm)
        assertFalse("the instrument is silent, a sung bar in its place", Freeze.isFrozen(vm.project.value, 0))
    }

    @Test
    fun unfreezingNeverTakesTheRedoneBarAway() {
        val vm = frozen()
        val file = redone(vm)
        vm.unfreezeTrack(0)
        pass(200)
        assertTrue("the redone bar is gone", vm.project.value.audioTracks.any { it.clip?.file == file })
    }

    /** A whole new take there does give the instrument back. */
    @Test
    fun control_aNewTakeOnAFrozenSoundGivesTheInstrumentBack() {
        val vm = frozen()
        val t = vm.project.value.audioTracks[0]
        assertFalse(Freeze.isFrozen(vm.project.value.withTake(PendingTake(track = t.id, file = "b.wav", name = "Voix", seconds = 4.0, start = 0, song = true, bpm = 120.0, replaces = "a.wav")), 0))
    }

    /** « Vider » on the frozen sound, then a loop put in a Live cell. */
    private fun loopAfterEmptied(): RhythmViewModel {
        val vm = frozen()
        vm.clearAudioClip(vm.project.value.audioTracks[0].id)
        pass(100)
        assertFalse("emptied: no longer frozen", Freeze.isFrozen(vm.project.value, 0))
        assertTrue(vm.placeInCell(SongPart.DRUMS, 0, Pcm(FloatArray(96_000) { sin(it * 0.03).toFloat() * 0.3f }, 1, 48_000), "Ma boucle"))
        waitUntil({ "never placed: ${vm.sampleTask.value}" }) { vm.project.value.audioTracks.any { it.clip != null } }
        pass(200)
        return vm
    }

    @Test
    fun aLoopOnAnEmptiedFrozenTrackLeavesTheInstrumentPlaying() {
        assertEquals("silenced in the song", emptySet<String>(), Freeze.mutedKeys(loopAfterEmptied().project.value))
    }

    /** « Dégeler » afterwards: the loop is not the frozen sound. */
    @Test
    fun aLoopOnAnEmptiedFrozenTrackIsNotUnfrozenAway() {
        val vm = loopAfterEmptied()
        vm.unfreezeTrack(0)
        pass(200)
        assertTrue("the loop is gone", vm.project.value.audioTracks.any { it.clip != null })
    }

    private fun named(): Pair<RhythmViewModel, String> {
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        pass(300)
        val sound = SoundLibrary.SYNTH[0]
        vm.applySynthPreset(sound.sound, name = sound.name)
        assertEquals("the app named it", sound.name, vm.project.value.track(0).name)
        return vm to sound.name
    }

    @Test
    fun aTrackPutOnASampledSoundLosesTheOldSoundsName() {
        val (vm, old) = named()
        assertTrue(vm.useAsTrackSound(tone, "Cloche"))
        waitUntil({ "never put" }) { vm.project.value.track(0).sampled?.name == "Cloche" }
        assertTrue("still « ${vm.project.value.track(0).name} »", vm.project.value.track(0).name != old)
    }

    @Test
    fun aTrackPutOnAGeneralMidiSoundLosesTheOldSoundsName() {
        val (vm, old) = named()
        vm.selectInstrument(InstrumentChoice(0, 0, "Piano"))
        assertTrue("still « ${vm.project.value.track(0).name} »", vm.project.value.track(0).name != old)
    }
}
