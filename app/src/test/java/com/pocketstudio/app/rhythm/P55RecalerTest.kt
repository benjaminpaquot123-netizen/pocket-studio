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
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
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

/** The phone's library for « Recaler »: it gives the length asked and notes the one it was given. */
@Implements(NativeEngine::class)
class P55Stretching {
    @Implementation
    fun isNative(): Boolean = true

    @Implementation
    fun stretchPcm(data: FloatArray, channels: Int, outFrames: Long, sampleRate: Int): FloatArray {
        given += data.size / channels
        return FloatArray((outFrames * channels).toInt()) { 0.1f }
    }

    companion object {
        val given = java.util.concurrent.CopyOnWriteArrayList<Int>()
    }
}

/** Lot P-55, S-74-5: « Je change le tempo après « Recaler » : la boucle est étirée depuis le son d'origine, pas depuis le son déjà étiré. » */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [P55Stretching::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine"])
class P55RecalerTest {
    @get:Rule
    val pristine = BenchPristineRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun noEngine() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 25_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(3)
        }
    }

    /** A loop of two bars at 100 BPM (4.8 s) in a song at 120. */
    private fun open(): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        P55Stretching.given.clear()
        val store = ProjectStore(File(app.filesDir, "projects"))
        val clip = AudioClip("a.wav", "Boucle", loopSteps = 32, offsetMs = 40f, bpm = 100.0, fit = true, scene = 0, seconds = 4.8)
        store.save("p55", Project(name = "p55", tempoBpm = 120.0, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder("p55"), "samples").apply { mkdirs() }, "a.wav"), Pcm(FloatArray(LENGTH) { 0.1f }, 1, 48_000))
        CurrentProject.set(app, "p55")
        val vm = RhythmViewModel(app)
        waitFor("the song open") { vm.project.value.name == "p55" && vm.padSamples.native("a.wav") != null }
        return vm
    }

    private fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!

    private fun realign(vm: RhythmViewModel, tempo: Double) {
        val was = clip(vm).file
        vm.session.edit { it.copy(tempoBpm = tempo) }
        vm.realignTake(0)
        waitFor("« Recaler » at $tempo") { clip(vm).file != was && clip(vm).bpm == tempo }
    }

    @Test
    fun aSecondRecalerStretchesTheSoundAsRecorded() {
        val vm = open()
        realign(vm, 120.0)
        realign(vm, 90.0)
        val asked = P55Stretching.given.toList()
        assertEquals("the sound given to each « Recaler »", listOf(LENGTH, LENGTH), asked)
        // The length is the one of the two bars at 90 BPM, from the sound as recorded.
        assertEquals(LENGTH * 100.0 / 90.0 / 48_000, clip(vm).seconds, 0.01)
    }

    /** « Inverser » and « Découper » in between are done again on the sound as recorded. */
    @Test
    fun aRecalerAfterOtherToolsStillStartsFromTheSoundAsRecorded() {
        val vm = open()
        realign(vm, 120.0)
        for (tool in listOf({ vm.reverseAudio(0) }, { vm.trimAudio(0, 0f, 0.5f) })) {
            val was = clip(vm).file
            tool()
            waitFor("the tool's sound") { clip(vm).file != was }
        }
        realign(vm, 90.0)
        realign(vm, 110.0)
        assertEquals("the sound given to each « Recaler »", listOf(LENGTH, LENGTH / 2, LENGTH / 2), P55Stretching.given.toList())
        assertEquals(LENGTH / 2 * 100.0 / 110.0 / 48_000, clip(vm).seconds, 0.01)
    }

    private companion object {
        const val LENGTH = 230_400
    }
}
