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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-85, taken from the « cherche » seats: a bar sung again after « Normaliser ». Red before the lot's repair. */
@RunWith(RobolectricTestRunner::class)
class C18t85CoupeTest {
    @get:Rule
    val pristine = BenchPristineRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() { NativeEngine.sink = null }

    private fun pass(ms: Long = 20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)); Thread.sleep(3) }

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 25_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass()
        }
    }

    /** A project of two bars at [tempo] with [clip] on its audio track, whose file is four seconds peaking at [peak] (0.25: as the bench's microphone). */
    private fun open(tempo: Double, clip: AudioClip, peak: Float): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val id = "coupe-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, Project(name = id, tempoBpm = tempo, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, "a.wav"),
            Pcm(FloatArray(4 * 48_000) { kotlin.math.sin(it * 0.05).toFloat() * peak }, 1, 48_000))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil({ "never opened" }) { vm.project.value.name == id && vm.padSamples.native("a.wav") != null }
        return vm
    }

    private fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!

    /** How loud bar 1, sung again, is beside bar 2, kept. */
    private fun redoneOverKept(normalised: Boolean, peak: Float = 0.25f): Float {
        val vm = open(120.0, AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0, take = 1), peak)
        if (normalised) {
            vm.normalizeAudio(0)
            waitUntil({ "never normalised: ${vm.notice.value}" }) { clip(vm).file != "a.wav" }
        }
        val before = clip(vm).file
        pass(300)
        vm.recordPunch(0, 1, 1)
        assertTrue("recording: ${vm.notice.value}", vm.audioRecording.value != null)
        waitUntil({ "never joined: ${vm.notice.value}" }) { clip(vm).file != before && !vm.takeSaving.value }
        val pcm = runBlocking { vm.padSamples.read(clip(vm).file) }!!
        fun peak(from: Double, to: Double): Float {
            var m = 0f
            for (i in (from * pcm.sampleRate).toInt() * pcm.channels until (to * pcm.sampleRate).toInt() * pcm.channels) m = maxOf(m, kotlin.math.abs(pcm.data[i]))
            return m
        }
        val redone = peak(0.3, 1.7)
        val kept = peak(2.3, 3.7)
        assertTrue("both bars sound: $redone $kept", redone > 0.05f && kept > 0.05f)
        return redone / kept
    }

    @Test
    fun aBarSungAgainAfterNormaliseIsAsLoudAsItsNeighbours() {
        val ratio = redoneOverKept(normalised = true)
        assertTrue("the bar sung again beside the others: $ratio", ratio > 0.7f && ratio < 1.4f)
    }

    /** The app was opened again since « Normaliser »: nothing noted how much louder the voice was made. */
    @Test
    fun aBarSungAgainAnotherDayAfterNormaliseIsAsLoudAsItsNeighbours() {
        val ratio = redoneOverKept(normalised = false, peak = 0.89f)
        assertTrue("the bar sung again beside the others: $ratio", ratio > 0.7f && ratio < 1.4f)
    }

    @Test
    fun control_aBarSungAgainAlone() {
        val ratio = redoneOverKept(normalised = false)
        assertTrue("the bar sung again beside the others: $ratio", ratio > 0.7f && ratio < 1.4f)
    }

}
