package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: a sound that cannot be read, and what is said of it. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSonIllisibleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM whose first beat is at [firstBeat]: its bass plays the first beat of each bar. */
    private class Sink(val firstBeat: Double = 0.0) : CommandSink {
        @Volatile var step = -1
        /** Not null: the reading of the bass waits for it. */
        @Volatile var gate: java.util.concurrent.CountDownLatch? = null
        @Volatile var waiting = false
        /** Not null: a sound being prepared, or a song being stretched, waits for it. */
        @Volatile var hold: java.util.concurrent.CountDownLatch? = null
        @Volatile var held = false
        private fun holdOn() { hold?.let { held = true; it.await(30, java.util.concurrent.TimeUnit.SECONDS) } }
        override fun currentStep(): Int = step
        override fun playPosition(): Double = step.toDouble()
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long { holdOn(); return synchronized(this) { next++ } }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            gate?.let { waiting = true; it.await(30, java.util.concurrent.TimeUnit.SECONDS) }
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                val u = (t - firstBeat) % 2.0
                if (stem == 1 && t >= firstBeat && u < 0.5) (0.5 * sin(2 * PI * 55 * u)).toFloat() else 0f
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long { holdOn(); return synchronized(this) { next++ } }
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18r-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun said(vm: RhythmViewModel) =
        listOfNotNull(vm.notice.value, vm.done.value, (vm.sampleTask.value as? SampleTask.Failed)?.message).joinToString(" / ")

    private fun clapSong() = Project().let { it.copy(drums = it.drums.withSample(4, PadSample("clap.wav", "Mon clap"))) }

    /** Opens the song with « Mon clap » on a pad, its file made by [write]; what is said once its sounds are in. */
    private fun openedWithClap(write: (File) -> Unit): Pair<RhythmViewModel, String> {
        val id = "c18r-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, clapSong().copy(name = id))
        write(File(File(store.folder(id), "samples").apply { mkdirs() }, "clap.wav"))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        repeat(100) { pass(50); Thread.sleep(5) }
        return vm to said(vm)
    }

    /** A project whose pad's sound is gone from the phone: opening it says so. */
    @Test
    fun openingAProjectWithAMissingSoundSaysSo() {
        val (vm, said) = openedWithClap { }
        assertEquals("the pad still bears its name", "Mon clap", vm.project.value.drums.lanes[4].sample?.name)
        assertEquals("the sound is not in", null, vm.padSamples.native("clap.wav"))
        assertTrue("something is said of the missing sound: « $said »", said.isNotEmpty())
    }

    /** The same project, the sound there: it is loaded and nothing has to be said. */
    @Test
    fun control_openingAProjectWithItsSoundLoadsIt() {
        val (vm, said) = openedWithClap { f -> FloatWav.write(f, Pcm(FloatArray(4800) { 0.2f }, 1, 48_000)) }
        assertNotNull(vm.padSamples.native("clap.wav"))
        assertEquals("", said)
    }

    /** A downloaded pack (kick, snare) chosen as the kit over my own snare; only [readable] can be decoded. */
    private fun packOverMySnare(readable: Set<String>): Pair<Project, String> {
        val kinds = listOf("kick", "snare")
        val folder = File(PackStore.dir(app), "c18pack").apply { mkdirs() }
        val files = kinds.map { File(folder, "$it.flac").apply { writeBytes(ByteArray(16)) } }
        File(folder, "pack.json").writeText(kinds.joinToString(",", """{"id":"c18pack","name":"Essai","sounds":[""", "]}") { """{"file":"$it.flac","kind":"$it","name":"$it 1"}""" })
        val pass = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, pass))
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 1_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray(48_000 * 4) { if (it % 2 == 1 && (it / 200) % 2 == 0) 0x40 else 0 }
        files.filter { it.nameWithoutExtension in readable }
            .forEach { ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(it), null), format, data) }
        try {
            val vm = open(Project().let { it.copy(drums = it.drums.withSample(2, PadSample("mine.wav", "Ma caisse"))) })
            vm.refreshPacks()
            waitUntil({ "the pack is not seen" }) { vm.packsOnPhone.value.any { it.id == "c18pack" } }
            vm.chooseKit("pack:c18pack")
            waitUntil({ "the pack never came: ${vm.sampleTask.value}" }) { vm.sampleTask.value !is SampleTask.Busy && vm.project.value.drums.lanes[0].sample != null }
            pass(100)
            return vm.project.value to said(vm)
        } finally {
            folder.deleteRecursively()
        }
    }

    /** The pack's snare cannot be read: my snare is not taken away without a word. */
    @Test
    fun aPackKitWithAnUnreadableSoundDoesNotTakeMineAwaySilently() {
        val (p, said) = packOverMySnare(setOf("kick"))
        val snare = p.drums.lanes[2].sample?.name
        assertTrue("snare pad: $snare; said: « $said »", snare != null || Regex("illisible|pas pu|ignor").containsMatchIn(said))
    }

    /** Both sounds read: the snare is the pack's. */
    @Test
    fun control_aPackKitWhoseSoundsAreReadPutsThem() {
        val (p, said) = packOverMySnare(setOf("kick", "snare"))
        assertNotNull(p.drums.lanes[2].sample)
        assertTrue("said: « $said »", said.contains("sur les 16 pads"))
    }

    private fun zipSaid(write: (File) -> Unit): String {
        val vm = open(Project())
        val f = File(app.cacheDir, "c18-x.zip").also(write)
        vm.importZip(Uri.fromFile(f))
        waitUntil({ "the import never ended" }) { vm.sampleTask.value is SampleTask.Failed }
        return said(vm)
    }

    /** A file that is no .zip at all is said not to be one, not to be an empty pack. */
    @Test
    fun aFileThatIsNoZipIsSaidSo() {
        val said = zipSaid { it.writeText("This is not an archive. ".repeat(50)) }
        assertTrue("said: « $said »", said.contains("n'est pas un .zip"))
    }

    /** A true .zip without any sound. */
    @Test
    fun control_aZipWithoutSoundsIsSaidEmpty() {
        val said = zipSaid { f -> ZipOutputStream(f.outputStream()).use { z -> z.putNextEntry(ZipEntry("readme.txt")); z.write(1); z.closeEntry() } }
        assertTrue("said: « $said »", said.contains("Aucun son"))
    }
}
