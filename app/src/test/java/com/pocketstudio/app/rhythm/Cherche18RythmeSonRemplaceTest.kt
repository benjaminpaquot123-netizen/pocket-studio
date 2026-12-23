package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: another sound put in place of one already there. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSonRemplaceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Stands in for the engine: sounds get a handle, nothing is played. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun tone() = Pcm(FloatArray(24_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "c18-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = "c18-replaced"))
        files.forEach { FloatWav.write(File(File(store.folder(id), "samples").apply { mkdirs() }, it), tone()) }
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == "c18-replaced" }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    /** The two hats of a downloaded kit cut each other (RhythmViewModel: « as on a drum machine »). */
    @Test
    fun anotherClosedHatStillCutsTheOpenOne() {
        val vm = open(
            Project().let { p ->
                p.copy(drums = p.drums.withSample(5, PadSample("ch.wav", "Fermé", choke = 1)).withSample(6, PadSample("oh.wav", "Ouvert", choke = 1)))
            }, "ch.wav", "oh.wav",
        )
        vm.selectPad(5)
        assertTrue(vm.placeOnPad(tone(), "Charley sec", oneShot = true))
        waitUntil("the sound never landed") { vm.project.value.drums.lanes[5].sample?.file != "ch.wav" }
        assertEquals("the open hat keeps its group", 1, vm.project.value.drums.lanes[6].sample!!.choke)
        assertEquals("the new closed hat no longer cuts the open one", 1, vm.project.value.drums.lanes[5].sample!!.choke)
    }

    /** The volume of the sampled track, as 392 for the synth: Plaits and the 303 keep theirs. */
    @Test
    fun anotherSoundOnTheKeyboardKeepsTheVolumeSet() {
        val vm = open(Project())
        fun sound() = vm.project.value.track(vm.selectedTrack.value).sampled
        vm.useAsTrackSound(tone(), "Premier")
        waitUntil("the first sound never landed") { sound()?.name == "Premier" }
        vm.editSampled("gain") { it.copy(gain = 0.4f) }
        vm.useAsTrackSound(tone(), "Autre")
        waitUntil("the other sound never landed") { sound()?.name == "Autre" }
        assertEquals(0.4f, sound()!!.gain, 0.001f)
    }
}
