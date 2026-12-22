package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.export.StemNullTest
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.TrackLayer
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the files « Sans les envois » of a track whose layer has its own reverb. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeEnvoisCouchesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            StemNullTest.writeWav(File(path), 1000) { 0.1 }
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "envois-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** The names of the files of a synth track, « un fichier par piste », « Sans les envois ». */
    private fun files(strip: List<Float>, layers: List<TrackLayer>): List<String> {
        val base = Project(drums = DrumPattern().toggle(0, 0), synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = listOf(SongPart(0)))
        val synth = InstrumentTrack.mixerChannel(0)
        val mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> c.copy(sends = if (i == synth) strip else listOf(0f, 0f)) })
        NativeEngine.sink = Sink()
        val vm = open(base.withTrack(base.track(0).copy(layers = layers)).copy(mixer = mixer))
        assertTrue("the layer is kept", vm.project.value.track(0).layers == layers.map { it.sanitized() })
        vm.setExportWhat(ExportWhat.Stems)
        vm.setExportFormat(ExportFormat.Wav)
        vm.setExportOptions(ExportOptions(stemsDry = true))
        vm.exportWav()
        waitUntil("the export never ended") { !vm.export.value.running && (vm.export.value.files.isNotEmpty() || vm.export.value.error != null) }
        assertNull(vm.export.value.error)
        return vm.export.value.files.map { f -> f.name.also { f.delete() } }
    }

    private fun has(names: List<String>, what: String) = assertTrue("no « $what » file: $names", names.any { it.contains(what) })

    private fun layer(vararg sends: Float) = TrackLayer(LayerSound(), sends = sends.toList())

    @Test
    fun control_theReverbOfTheTrackHasItsFile() = has(files(listOf(0.6f, 0f), listOf(layer(0f, 0f))), "reverbe")

    @Test
    fun theReverbOfALayerHasItsFile() = has(files(listOf(0f, 0f), listOf(layer(0.6f, 0f))), "reverbe")

    @Test
    fun theEchoOfALayerHasItsFile() = has(files(listOf(0f, 0f), listOf(layer(0f, 0.6f))), "echo")
}
