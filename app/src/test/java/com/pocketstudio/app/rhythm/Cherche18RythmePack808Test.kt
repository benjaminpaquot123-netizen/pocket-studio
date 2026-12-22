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
import org.junit.Assert.assertFalse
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
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: a pack chosen as the kit over a written 808 line. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePack808Test {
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

    /** A trap song of the assistant, then a small downloaded pack ([sounds]) chosen as the kit: the song and the message shown. */
    private fun packOnTrap(kinds: List<String>): Pair<Project, String> {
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
        files.forEach { ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(it), null), format, data) }
        try {
            val sink = Sink()
            val vm = open(trap(), sink)
            vm.refreshPacks()
            waitUntil({ "the pack is not seen" }) { vm.packsOnPhone.value.any { it.id == "c18pack" } }
            assertEquals(PadVoice.BASS_808, vm.project.value.padVoices[StudioDrums.LANE_808]?.kind)
            assertTrue("the 808 line is written", vm.project.value.scenes.any { it.drums.lanes[StudioDrums.LANE_808].hits.isNotEmpty() })
            vm.chooseKit("pack:c18pack")
            waitUntil({ "the pack never came: ${vm.sampleTask.value}" }) { vm.sampleTask.value is SampleTask.Idle && vm.project.value.drums.lanes.any { l -> l.sample != null } }
            pass(100)
            return vm.project.value to listOfNotNull(vm.done.value, vm.notice.value).joinToString(" / ")
        } finally {
            folder.deleteRecursively()
        }
    }

    private fun trap(): Project {
        val style = StarterWizard.style("trap")!!
        val parts = StarterWizard.defaultParts(style).associateWith { part -> StarterWizard.soundsFor(part, style).first() }
        return StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    private fun check(kinds: List<String>) {
        val (p, said) = packOnTrap(kinds)
        val lane = p.drums.lanes[StudioDrums.LANE_808]
        assertTrue("the 808 pad plays « ${lane.sample?.name} », nothing says the bass left: « $said »", lane.sample == null || "808" in said)
    }

    @Test
    fun aPackKitKeepsThe808BassOrSaysSo() = check(listOf("kick", "snare", "clap", "hat"))

    /** One snare only: nothing for the 808 pad, its bass stays. */
    @Test
    fun control_aPackOfOneSnareLeavesThe808() = check(listOf("snare"))
}
