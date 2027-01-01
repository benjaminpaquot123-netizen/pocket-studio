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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** Lot P-55, S-74-5: « Je change le tempo après « Recaler » : la boucle est étirée depuis le son d'origine, pas depuis le son déjà étiré. » */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [StretchingEngine::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine"])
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

    /**
     * A loop of two bars at 100 BPM (4.8 s) in a song at 120. One point in six is louder: [StretchingEngine] keeps five points
     * in six from 100 to 120, never those. They are heard again only if the next stretch starts from the sound as recorded.
     */
    private fun open(): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val store = ProjectStore(File(app.filesDir, "projects"))
        val clip = AudioClip("a.wav", "Boucle", loopSteps = 32, offsetMs = 40f, bpm = 100.0, fit = true, scene = 0, seconds = 4.8)
        store.save("p55", Project(name = "p55", tempoBpm = 120.0, drums = DrumPattern(steps = 32), audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))))
        FloatWav.write(File(File(store.folder("p55"), "samples").apply { mkdirs() }, "a.wav"), Pcm(FloatArray(LENGTH) { if (it % 6 == 5) MARK else 0.1f }, 1, 48_000))
        CurrentProject.set(app, "p55")
        val vm = RhythmViewModel(app)
        waitFor("the song open") { vm.project.value.name == "p55" && vm.padSamples.native("a.wav") != null }
        return vm
    }

    private fun clip(vm: RhythmViewModel) = vm.project.value.audioTracks[0].clip!!

    private fun marked(vm: RhythmViewModel) = vm.padSamples.read(clip(vm).file).data.any { it > MARK - 0.05f }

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
        assertFalse("control: the first one loses the marks", marked(vm))
        realign(vm, 90.0)
        assertTrue("stretched from the sound as recorded", marked(vm))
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
        assertTrue("stretched from the sound as recorded", marked(vm))
        assertEquals(LENGTH / 2 * 100.0 / 110.0 / 48_000, clip(vm).seconds, 0.01)
    }

    private companion object {
        const val LENGTH = 230_400
        const val MARK = 0.5f
    }
}
