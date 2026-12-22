package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

/** CHERCHE-18, zone « rythme »: the pads, their kits, their packs and the slicer. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePadsTest {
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
    @Test
    fun shiftingAPadWithItsOwnLoopKeepsEveryHitHeard() {
        val vm = open()
        vm.selectPad(0)
        listOf(0, 3, 6, 9).forEach(vm::toggleStep)
        vm.setPadLength(12)
        vm.rotatePad(-1)
        val lane = vm.project.value.drums.lanes[0]
        assertEquals("the hits heard after « ⇠ »", setOf(2, 5, 8, 11), lane.hits.keys.filter { it < 12 }.toSet())
    }

    /** The kit already in place chosen again: « Annuler » beside « Fait : kit… » must not take the last hit written. */
    @Test
    fun choosingTheKitAlreadyThereThenUndoKeepsTheLastHit() {
        val vm = open()
        vm.chooseKit("builtin:${Project.KIT_V3}")
        vm.dismissDone()
        vm.toggleHit(4, 7)
        assertNotNull(vm.project.value.drums.lanes[4].hits[7])
        vm.chooseKit("builtin:${Project.KIT_V3}")
        if (vm.done.value != null) vm.undoDone()
        assertNotNull("the hit written before the kit", vm.project.value.drums.lanes[4].hits[7])
    }

    /** « Fait : kit Classique… Annuler » still shown, a hit written meanwhile: « Annuler » undoes what it names, or is gone. */
    @Test
    fun undoBesideDoneTakesBackWhatItNames() {
        val vm = open(Project(kitVersion = Project.KIT_V3))
        vm.chooseKit("builtin:${Project.KIT_V1}")
        assertNotNull(vm.done.value)
        vm.toggleHit(4, 7)
        if (vm.done.value != null) {
            vm.undoDone()
            assertNotNull("the hit written after the kit stays", vm.project.value.drums.lanes[4].hits[7])
        }
    }

    /** « Découper », then « Grille » before the attacks are found: « Sur les pads » must come back. */
    @Test
    fun theGridChosenWhileTheAttacksAreLookedForCanBeApplied() {
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, PadSample("loop.wav", "Boucle"))) }, "loop.wav")
        vm.selectPad(0)
        vm.openSlicer()
        assertTrue(vm.slicer.value!!.busy)
        vm.setSliceMode(SliceMode.Grid)
        repeat(100) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        assertFalse("« Sur les pads » stays grey for good", vm.slicer.value!!.busy)
    }

    /** A pad played an octave up and backwards, cut in slices: the slices keep how it sounds. */
    @Test
    fun theSlicesKeepThePadsPitchAndDirection() {
        val source = PadSample("loop.wav", "Boucle", pitch = 12f, reverse = true)
        val slices = Slicer.toPads(source, Slicer.grid(4), 0)
        assertEquals("the pitch", listOf(12f, 12f, 12f, 12f), slices.map { it.second.pitch })
        assertTrue("backwards", slices.all { it.second.reverse })
    }

    /** A pack numbered 1 to 12: pad 2 gets sound 2, not sound 10. */
    @Test
    fun aNumberedPackGoesOnThePadsInItsOwnOrder() {
        val zip = zipOf((1..12).map { "Kick $it.wav" })
        val files = ZipPack.extractAudio(zip.inputStream(), File(app.cacheDir, "c18-out"), 16, setOf("wav"))
        assertEquals((1..12).map { "Kick $it.wav" }, files.map { it.second })
    }

    /** The phone is full: the pack's sounds could not be kept; the app says so, not that the files cannot be read. */
    @Test
    fun aPackOnAFullPhoneIsNotSaidUnreadable() {
        val vm = open()
        val zip = zipOf(listOf("Kick.wav", "Snare.wav"))
        // The folder of the sounds cannot be written (as on a full phone).
        val samples = File(ProjectStore(File(app.filesDir, "projects")).folder(id), "samples")
        samples.deleteRecursively()
        samples.writeBytes(byteArrayOf(1))
        vm.importZip(Uri.fromFile(zip))
        waitUntil("the import never ended") { vm.sampleTask.value is SampleTask.Failed || vm.sampleTask.value is SampleTask.Idle }
        val said = (vm.sampleTask.value as SampleTask.Failed).message
        assertFalse("said: $said", said.contains("illisible"))
    }

    /** One long recording among the sounds: the others go on the pads, or the reason said is the true one. */
    @Test
    fun aPackWithOneHugeSoundIsNotSaidOver256Mo() {
        val vm = open()
        val wav = File(app.cacheDir, "c18-tone.wav").also { FloatWav.write(it, tone(0.1f)) }.readBytes()
        val zip = File(app.cacheDir, "c18-huge.zip")
        ZipOutputStream(zip.outputStream().buffered()).use { z ->
            z.putNextEntry(ZipEntry("Ambiance.wav"))
            val block = ByteArray(1 shl 20)
            repeat(65) { z.write(block) }
            z.closeEntry()
            z.putNextEntry(ZipEntry("Kick.wav")); z.write(wav); z.closeEntry()
        }
        vm.importZip(Uri.fromFile(zip))
        waitUntil("the import never ended") { vm.sampleTask.value is SampleTask.Failed || vm.sampleTask.value is SampleTask.Idle }
        val said = (vm.sampleTask.value as? SampleTask.Failed)?.message.orEmpty()
        assertFalse("65 Mo said: $said", said.contains("256 Mo"))
    }

    private companion object {
        const val MARK = "Cherche 18"
    }
}
