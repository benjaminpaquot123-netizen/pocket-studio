package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.sin

/** C18T-81 (226): a sound whose track is gone while it was being read. The `control_` tests were green before the correction. */
@RunWith(RobolectricTestRunner::class)
class C18t81AccordsEssayesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private lateinit var id: String

    private var opened: RhythmViewModel? = null

    @After
    fun end() {
        opened?.let { vm -> if (vm.transport.value.playing) vm.togglePlay() }
        idle(500)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        id = "c18-accords-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        idle(300)
        opened = vm
        return vm
    }

    private fun horn() = Pcm(FloatArray(24_000 * 2) { i -> sin(i / 2 * 0.05).toFloat() * 0.4f }, 2, 48_000)

    /** A sound on its way to an audio track, the track removed meanwhile, another one added. */
    @Test
    fun aSoundWhoseTrackIsGoneIsNotPlacedOnAnotherTrack() {
        val vm = open(Project().addAudioTrack("Voix")!!)
        vm.placeOnAudioTrack(horn(), "Klaxon")
        vm.removeAudioTrack(vm.project.value.audioTracks.single().id)
        vm.addAudioTrack()
        waitUntil("the sound never ends") { vm.sampleTask.value !is SampleTask.Busy }
        idle(100)
        assertEquals("the new track is empty", null, vm.project.value.audioTracks.single().clip)
    }

    @Test
    fun control_aSoundGoesToItsTrack() {
        val vm = open(Project().addAudioTrack("Voix")!!)
        vm.placeOnAudioTrack(horn(), "Klaxon")
        waitUntil("the sound never ends") { vm.sampleTask.value !is SampleTask.Busy }
        assertNotNull(vm.project.value.audioTracks.single().clip)
    }

    /** The same for a sound on its way to the keys of an instrument track. */
    @Test
    fun aSoundForTheKeysWhoseTrackIsGoneIsNotPutOnAnotherTrack() {
        val vm = open(Project().addTrack()!!)
        vm.selectTrack(1)
        assertTrue(vm.useAsTrackSound(horn(), "Klaxon"))
        vm.removeTrack(1)
        vm.addTrack()
        assertNotNull("the new track bears the same number", vm.project.value.tracks.firstOrNull { it.id == 1 })
        waitUntil("the sound never ends") { vm.trackSoundBusy.value != RhythmViewModel.BUSY_TRACK_SOUND }
        idle(100)
        assertEquals("the new track keeps its own sound", null, vm.project.value.track(1).sampled.file)
    }

    @Test
    fun control_aSoundForTheKeysGoesToItsTrack() {
        val vm = open(Project().addTrack()!!)
        vm.selectTrack(1)
        assertTrue(vm.useAsTrackSound(horn(), "Klaxon"))
        waitUntil("the sound never ends") { vm.trackSoundBusy.value != RhythmViewModel.BUSY_TRACK_SOUND }
        assertNotNull(vm.project.value.track(1).sampled.file)
    }

    /** The only track deleted (it is hidden), then a sound for the keys: the track comes back with it. */
    @Test
    fun control_aSoundForTheKeysBringsTheHiddenFirstTrackBack() {
        val vm = open(Project())
        vm.removeFirstTrack()
        assertTrue(vm.useAsTrackSound(horn(), "Klaxon"))
        waitUntil("the sound never ends") { vm.trackSoundBusy.value != RhythmViewModel.BUSY_TRACK_SOUND }
        assertNotNull(vm.project.value.track(0).sampled.file)
    }
}
