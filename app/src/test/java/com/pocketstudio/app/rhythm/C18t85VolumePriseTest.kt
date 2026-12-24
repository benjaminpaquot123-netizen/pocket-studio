package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import kotlinx.coroutines.runBlocking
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

/** C18T-85, taken from the « cherche » seats: « Normaliser » and the volume of the clip. Red before the lot's repair. */
@RunWith(RobolectricTestRunner::class)
class C18t85VolumePriseTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() { NativeEngine.sink = null }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
    }

    /** A take peaking at 0.2 in its file, its volume at [gain] (what a quiet first take gets by itself: up to 4). */
    private fun open(gain: Float): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "prise-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        val clip = AudioClip("take.wav", "Voix", 1.0, take = 1, gain = gain)
        store.save(id, Project(name = id, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, "take.wav"),
            Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.2f }, 1, 48_000))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("never opened") { vm.project.value.name == id && vm.padSamples.native("take.wav") != null }
        return vm
    }

    private fun peak(pcm: Pcm?) = pcm!!.data.maxOf { kotlin.math.abs(it) }

    private fun heardAfterNormalize(gain: Float): Float {
        val vm = open(gain)
        vm.normalizeAudio(0)
        waitUntil("never normalised") { vm.project.value.audioTracks[0].clip?.file != "take.wav" }
        val clip = vm.project.value.audioTracks[0].clip!!
        return peak(runBlocking { vm.padSamples.read(clip.file) }) * clip.gain
    }

    @Test
    fun normaliseLeavesAQuietTakeUnderItsCeiling() {
        val heard = heardAfterNormalize(4f)
        assertTrue("loudest point heard: $heard", heard <= 1.42f)
    }

    @Test
    fun control_aTakeAtItsPlainVolume() = assertEquals(0.89f, heardAfterNormalize(1f), 0.02f)

    /** A volume moved while the sound is worked out is the one that stays. */
    @Test
    fun control_aVolumeMovedMeanwhileStays() {
        val vm = open(4f)
        vm.normalizeAudio(0)
        vm.setAudioGain(0, 0.5f)
        waitUntil("never normalised") { vm.project.value.audioTracks[0].clip?.file != "take.wav" }
        assertEquals(0.5f, vm.project.value.audioTracks[0].clip!!.gain, 0f)
    }
}
