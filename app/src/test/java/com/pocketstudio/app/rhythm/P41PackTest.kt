package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration

/** Lot P-41: a pack says which of its sounds were cut (S-88-2) and, stopped, how many did not go in (N-87-2). */
@RunWith(RobolectricTestRunner::class)
class P41PackTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var id = ""

    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @Before fun setUp() { I18n.lang = Lang.FR }

    @After
    fun tearDown() {
        repeat(10) { pass(50); Thread.sleep(5) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) { assertTrue(what, System.currentTimeMillis() < until); pass(20); Thread.sleep(5) }
    }

    private fun open(p: Project = Project()): RhythmViewModel {
        id = "p41-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = MARK))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        return vm
    }

    /** A sound file of [seconds]. */
    private fun soundFile(seconds: Int, tag: String): Uri {
        val through = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, through))
        val file = File(app.cacheDir, "p41-$tag.m4a").apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 8_000, 1).apply {
            setLong(MediaFormat.KEY_DURATION, seconds * 1_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray(seconds * 8_000 * 2) { if (it % 2 == 1 && (it / 50) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    /** What stays written under the pads once the pack is in ("" = nothing). */
    private fun imported(vm: RhythmViewModel, vararg sounds: Pair<String, Int>, more: Int = 0): String {
        val files = sounds.map { (name, seconds) -> soundFile(seconds, name) to "$name.m4a" }
        vm.importPack("Lecture", "Vide") { _, _, total -> files.also { total(it.size + more) } }
        waitUntil("the import never ended") { vm.sampleTask.value !is SampleTask.Busy }
        return (vm.sampleTask.value as? SampleTask.Failed)?.message.orEmpty()
    }

    private fun onPads(vm: RhythmViewModel) = vm.project.value.drums.lanes.count { it.sample != null }

    @Test
    fun thePackSaysWhichSoundsWereCut() {
        val vm = open()
        val said = imported(vm, "Longue nappe" to 130, "Court" to 2)
        assertEquals("control: both are on the pads", 2, onPads(vm))
        assertTrue("said: « $said »", "Longue nappe" in said && "2 minutes" in said)
        assertFalse("the short one was not cut: « $said »", "Court" in said)
    }

    /** Control: nothing cut, nothing said. */
    @Test
    fun control_aPackOfShortSoundsSaysNothing() = assertEquals("", imported(open(), "Un" to 1, "Deux" to 2))

    /** No room on the phone: nothing can be written where the project keeps its sounds. */
    private fun full(vm: RhythmViewModel) {
        val dir = File(File(app.filesDir, "projects"), "$id/samples")
        dir.deleteRecursively()
        dir.parentFile!!.mkdirs()
        dir.writeText("in the way")
    }

    @Test
    fun anImportStoppedSaysHowManySoundsDidNotGoIn() {
        val vm = open()
        full(vm)
        val said = imported(vm, "Un" to 1, "Deux" to 2, "Trois" to 1)
        assertEquals("control: none went in", 0, onPads(vm))
        assertTrue("said: « $said »", Regex("\\b3\\b").containsMatchIn(said))
    }

    /** Those there was no pad for did not go in either. */
    @Test
    fun theSoundsWithoutAPadAreCountedWithThem() {
        val vm = open()
        full(vm)
        val said = imported(vm, "Un" to 1, "Deux" to 2, more = 5)
        assertTrue("said: « $said »", Regex("\\b7\\b").containsMatchIn(said))
    }

    private companion object { const val MARK = "p41" }
}
