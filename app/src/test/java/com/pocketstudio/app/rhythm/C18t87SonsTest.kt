package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.Project
import org.junit.After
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** C18T-87: a kit in a full memory, over an 808 kit, or under a file being imported. */
@RunWith(RobolectricTestRunner::class)
class C18t87SonsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var clock = 0
        @Volatile var mark = 0
        /** The phone's memory is full: a sound handed to the engine does not fit. */
        @Volatile var full = false
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            if (full) throw OutOfMemoryError("bench: no memory left")
            return next++
        }
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int,
        ): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun sceneSwaps(): Int = 0
    }

    private val sink = Sink()
    private var latch: CountDownLatch? = null

    @After
    fun tearDown() {
        latch?.countDown()
        BenchMic.unplug()
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle(50)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18d-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    private val tone = Pcm(FloatArray(48_000) { 0.4f * kotlin.math.sin(it * 0.03f) }, 1, 48_000)

    /** Every word the app has for the user about it. */
    private fun RhythmViewModel.said(): String? = notice.value ?: (sampleTask.value as? SampleTask.Failed)?.message

    private val passThrough = ShadowMediaCodec.CodecConfig.Codec { input, output ->
        latch?.await(30, TimeUnit.SECONDS)
        val n = minOf(input.remaining(), output.remaining())
        output.put(input.duplicate().also { it.limit(it.position() + n) })
        input.position(input.position() + n)
    }

    /** A file the phone can read: a half second tone. */
    private fun readable(file: File): Uri {
        file.parentFile!!.mkdirs()
        file.writeBytes(ByteArray(64) { it.toByte() })
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_VORBIS, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, passThrough))
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_VORBIS, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 500_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_8BIT)
        }
        val data = ByteArray(48_000) { (128 + 60 * kotlin.math.sin(it / 2 * 0.06)).toInt().toByte() }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    private fun pack(id: String, vararg kinds: String): PackManifest {
        val m = PackManifest(id = id, name = "Boite $id", sounds = kinds.mapIndexed { i, k -> PackSound("s$i.ogg", k, "Son $i") })
        val dir = File(PackStore.dir(app), id).apply { mkdirs() }
        m.sounds.forEach { readable(File(dir, it.file)) }
        File(dir, "pack.json").writeText(kotlinx.serialization.json.Json.encodeToString(PackManifest.serializer(), m))
        return m
    }

    private fun RhythmViewModel.withPack(m: PackManifest) {
        refreshPacks()
        waitUntil("the pack never showed") { packsOnPhone.value.any { it.id == m.id } }
    }

    private val kinds = arrayOf("kick", "snare", "clap", "hat", "open_hat", "tom", "perc", "ride", "fx")

    private fun kitOver808(m: PackManifest): RhythmViewModel {
        val vm = open(Project())
        vm.chooseKit("kit808:trap")
        waitUntil("no 808") { vm.project.value.padVoices.isNotEmpty() && vm.sampleTask.value is SampleTask.Idle }
        vm.withPack(m)
        vm.chooseKit("pack:${m.id}")
        waitUntil("the kit never came: ${vm.sampleTask.value}") { vm.project.value.drums.lanes.any { it.sample != null } && vm.sampleTask.value is SampleTask.Idle }
        return vm
    }

    @Test
    fun s02_aKitLeavesNoVoiceOfTheKitBefore() {
        val vm = kitOver808(pack("caisses", "snare"))
        val left = vm.project.value.padVoices.filterKeys { vm.project.value.drums.lanes[it].sample == null }
        assertTrue("« ${vm.done.value} », and the 808 kit still plays on pads ${left.keys.map { it + 1 }}", left.isEmpty())
    }

    @Test
    fun controlS02_aFullPackCoversEveryPad() {
        val vm = kitOver808(pack("complet", *kinds))
        assertTrue(vm.project.value.drums.lanes.all { it.sample != null })
    }

    private fun withFullMemory(ask: (RhythmViewModel, PackManifest) -> Unit): RhythmViewModel {
        val m = pack("lourd", *kinds)
        val vm = open(Project())
        vm.withPack(m)
        val before = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, _ -> }
        try {
            sink.full = true
            ask(vm, m)
            val until = System.currentTimeMillis() + 15_000
            while (vm.sampleTask.value is SampleTask.Busy && System.currentTimeMillis() < until) {
                try { idle(50) } catch (e: OutOfMemoryError) { break }
            }
        } finally {
            sink.full = false
            Thread.setDefaultUncaughtExceptionHandler(before)
        }
        return vm
    }

    @Test
    fun s10_aKitTooBigForTheMemorySaysSoAndLetsGo() {
        val vm = withFullMemory { v, m -> v.chooseKit("pack:${m.id}") }
        assertTrue("the app falls or waits for ever: ${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
    }

    /** One's own file in the same full memory: said, the page free again. */
    @Test
    fun controlS10_anImportedFileInAFullMemorySaysSo() {
        val file = readable(File(app.cacheDir, "import/gros.ogg"))
        val vm = withFullMemory { v, _ -> v.selectPad(0); v.importSample(file) }
        assertTrue("${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Failed)
    }

    private fun importWhile(busy: Boolean): Pair<RhythmViewModel, () -> Unit> {
        val m = pack("lent", *kinds)
        val file = readable(File(app.cacheDir, "import/mien.ogg"))
        val vm = open(Project())
        vm.withPack(m)
        vm.selectPad(0)
        if (busy) {
            latch = CountDownLatch(1)
            vm.chooseKit("pack:${m.id}")
            assertTrue("${vm.sampleTask.value}", vm.sampleTask.value is SampleTask.Busy)
        }
        vm.importSample(file)
        return vm to { latch?.countDown(); Unit }
    }

    @Test
    fun s11_aSoundImportedWhileAKitComesIsKeptOrRefusedAloud() {
        val (vm, go) = importWhile(busy = true)
        val refused = vm.said()
        go()
        waitUntil("never ended ${vm.sampleTask.value}") { vm.sampleTask.value !is SampleTask.Busy && vm.done.value != null }
        idle(2000)
        val name = vm.project.value.drums.lanes[0].sample?.name
        assertTrue("pad 1 has « $name » in place of my file, nothing said", refused != null || name?.contains("mien") == true)
    }

    @Test
    fun controlS11_aloneMyFileIsOnThePad() {
        val (vm, _) = importWhile(busy = false)
        waitUntil("never came: ${vm.sampleTask.value}") { vm.project.value.drums.lanes[0].sample != null }
        idle(1000)
        assertTrue(vm.project.value.drums.lanes[0].sample!!.name!!.contains("mien"))
    }
}
