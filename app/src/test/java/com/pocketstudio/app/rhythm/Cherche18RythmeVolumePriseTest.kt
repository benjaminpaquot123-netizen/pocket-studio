package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.library.MySoundLibrary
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

/** CHERCHE-18, zone « rythme »: the volume the app gave a quiet take, forgotten by the tools that follow. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeVolumePriseTest {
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

    private fun keptPeak(gain: Float): Float {
        val vm = open(gain)
        val before = runBlocking { MySoundLibrary.refresh(app) }.map { it.id }.toSet()
        assertTrue(vm.keepAudioClipInLibrary(0))
        var kept = runBlocking { MySoundLibrary.refresh(app) }
        waitUntil("never kept") { kept = runBlocking { MySoundLibrary.refresh(app) }; kept.size == before.size + 1 }
        return peak(runBlocking { MySoundLibrary.load(app, kept.first { it.id !in before }.id) })
    }

    @Test
    fun aKeptTakeSoundsAsLoudAsOnItsTrack() = assertEquals(0.8f, keptPeak(4f), 0.03f)

    @Test
    fun control_aKeptTakeAtItsPlainVolume() = assertEquals(0.2f, keptPeak(1f), 0.01f)
}
