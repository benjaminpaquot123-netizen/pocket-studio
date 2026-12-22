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
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.firstTrackDeleted
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** CHERCHE-18, zone « rythme »: gestures whose twin does it right. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeJumeauxTest {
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

    private lateinit var id: String

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun tone(seconds: Float = 1f) =
        Pcm(FloatArray((48_000 * seconds).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    /** Opens [p] with the sounds [files] on disk. */
    private fun open(p: Project = Project(name = MARK), vararg files: String): RhythmViewModel {
        id = "c18-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        val named = p.copy(name = MARK)
        store.save(id, named)
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), tone())
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    private fun zipOf(names: List<String>): File {
        val wav = File(app.cacheDir, "c18-tone.wav").also { FloatWav.write(it, tone(0.1f)) }.readBytes()
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { z ->
            names.forEach { z.putNextEntry(ZipEntry(it)); z.write(wav); z.closeEntry() }
        }
        return File(app.cacheDir, "c18-pack.zip").also { it.writeBytes(bytes.toByteArray()) }
    }

    /** A pad that loops over 12 steps of its own: « ⇠ » moves every hit, none may fall where the pad never plays. */
    private fun full(): Project = (1..7).fold(Project()) { p, i -> p.addTrack("P$i", 0)!! }

    @Test
    fun aTrackIsAddedAfterTheFirstOfEightIsDeleted() {
        val vm = open(full())
        vm.deleteTrack(0)
        assertTrue(vm.project.value.firstTrackDeleted)
        vm.dismissNotice()
        vm.addTrackOf(TrackKind.Melody)
        assertFalse("refused: ${vm.notice.value}", vm.project.value.firstTrackDeleted)
    }

    @Test
    fun control_aTrackIsAddedAfterAnotherOfEightIsDeleted() {
        val vm = open(full())
        vm.deleteTrack(3)
        assertEquals(6, vm.project.value.tracks.size)
        vm.addTrackOf(TrackKind.Melody)
        assertEquals(7, vm.project.value.tracks.size)
    }

    /** What live pad 1 plays once given the drum pad's sound: seconds and beats. */
    private fun livePadFrom(sample: PadSample): Pair<Double, Double> {
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(2, sample)) }, "loop.wav")
        waitUntil("the sound is known") { vm.padSamples.info.value["loop.wav"] != null }
        vm.liveFromDrumPad(0, 2)
        waitUntil("the live pad has it") { vm.project.value.live.at(0)?.let { vm.padSamples.info.value[it.file] } != null }
        val clip = vm.project.value.live.at(0)!!
        return vm.padSamples.info.value[clip.file]!!.seconds to clip.beats.toDouble()
    }

    @Test
    fun aCutPadGoesToTheLiveCut() {
        val (seconds, _) = livePadFrom(PadSample("loop.wav", "Boucle 3", start = 0.25f, end = 0.5f))
        assertEquals("the quarter that the pad plays", 0.25, seconds, 0.02)
    }

    @Test
    fun control_aWholePadGoesToTheLiveWhole() {
        val (seconds, _) = livePadFrom(PadSample("loop.wav", "Boucle"))
        assertEquals(1.0, seconds, 0.02)
    }

    private companion object {
        const val MARK = "C18 jumeaux"
    }
}
