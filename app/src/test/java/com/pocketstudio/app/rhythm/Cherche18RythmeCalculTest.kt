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

/** CHERCHE-18, zone « rythme »: another tempo, another kit, an emptied track while a sound is being prepared. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeCalculTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM whose first beat is at [firstBeat]: its bass plays the first beat of each bar. */
    private class Sink(val firstBeat: Double = 0.0) : CommandSink {
        /** The arpeggiator switched on or off, track by track, in order. */
        val arps = java.util.Collections.synchronizedList(ArrayList<Pair<Int, Boolean>>())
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
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == EXPRESSION && (a and 0xffff) == NativeEngine.EXPR_ARP_ON) arps += (a shr 16) to (value > 0.5f)
        }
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

    private fun withSong(vm: RhythmViewModel, firstBeat: Double) {
        val dir = StemStore.dirFor(app, "c18-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = firstBeat, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    private companion object {
        /** NativeEngine's CMD_EXPRESSION. */
        const val EXPRESSION = 60
    }

    /** A song that follows the project: 130 BPM asked, then [then] while its fitted copy is still being made. */
    private fun fitting(then: Double): RhythmViewModel {
        val sink = Sink()
        val vm = open(Project(tempoBpm = 120.0), sink)
        withSong(vm, 0.0)
        val gate = CountDownLatch(1)
        sink.hold = gate
        vm.setTempo(130.0)
        waitUntil({ "the song is never fitted" }) { sink.held }
        assertTrue("« Calage… » is shown", vm.remixStretching.value)
        vm.setTempo(then)
        pass(50)
        sink.hold = null
        gate.countDown()
        repeat(150) { pass(20); Thread.sleep(10) }
        return vm
    }

    @Test
    fun control_theFittingEndsAtAnotherTempoWithinReach() = assertFalse(fitting(140.0).remixStretching.value)

    @Test
    fun theFittingEndsWhenTheTempoGoesOutOfReach() {
        val vm = fitting(50.0)
        assertTrue("said: ${vm.notice.value}", vm.notice.value?.contains("trop loin") == true)
        assertFalse("« Calage de la chanson… » still turns", vm.remixStretching.value)
    }

    /** A downloaded pack of one kick, chosen as the kit; « Studio » chosen after it: [during] its loading, or once it is there. */
    private fun studioAfterThePack(during: Boolean): Pair<Project, String?> {
        val folder = File(PackStore.dir(app), "c18pack").apply { mkdirs() }
        val file = File(folder, "kick.flac").apply { writeBytes(ByteArray(16)) }
        File(folder, "pack.json").writeText("""{"id":"c18pack","name":"Essai","sounds":[{"file":"kick.flac","kind":"kick","name":"Kick 1"}]}""")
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
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        try {
            val sink = Sink()
            val vm = open(Project(), sink)
            vm.refreshPacks()
            waitUntil({ "the pack is not seen" }) { vm.packsOnPhone.value.any { it.id == "c18pack" } }
            val gate = CountDownLatch(1)
            sink.hold = gate
            vm.chooseKit("pack:c18pack")
            waitUntil({ "the pack is never prepared: ${vm.sampleTask.value}" }) { sink.held }
            if (during) vm.chooseKit("builtin:3")
            pass(50)
            val said = vm.notice.value
            sink.hold = null
            gate.countDown()
            waitUntil({ "the pack never ends: ${vm.sampleTask.value}" }) { vm.sampleTask.value is SampleTask.Idle }
            if (!during) {
                assertTrue("the pack's kick is on its pad", vm.project.value.drums.lanes[0].sample != null)
                vm.chooseKit("builtin:3")
            }
            pass(100)
            return vm.project.value to said
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test
    fun control_studioChosenOnceThePackIsThere() =
        assertTrue(studioAfterThePack(during = false).first.drums.lanes.all { it.sample == null })

    @Test
    fun theLastKitChosenIsTheOneOnThePads() {
        val (p, said) = studioAfterThePack(during = true)
        assertTrue(
            "« Studio » chosen last, nothing refused ($said), pads of the pack: ${p.drums.lanes.count { it.sample != null }}",
            said?.contains("Patiente") == true || p.drums.lanes.all { it.sample == null },
        )
    }

    /** The real bench engine whose sounds wait for [hold]. */
    private class Slow(val engine: BenchEngine = BenchEngine()) : CommandSink by engine {
        @Volatile var hold: CountDownLatch? = null
        @Volatile var held = false
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            hold?.let { held = true; it.await(30, java.util.concurrent.TimeUnit.SECONDS) }
            return engine.sampleCreate(data, channels, sampleRate)
        }
    }

    /** « Refaire » a bar; the track emptied (or not) while the new passage is being joined. The files the track and the safety folder still hold. */
    private fun redone(emptied: Boolean): Pair<List<String>, List<String>> {
        val base = Project(tempoBpm = 120.0).addAudioTrack("Voix")!!
        val t = base.audioTracks.last()
        val id = "c18p-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, base.withAudioTrack(t.copy(clip = AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, bpm = 120.0, take = 1))).copy(name = id))
        val folder = File(store.folder(id), "samples").apply { mkdirs() }
        FloatWav.write(File(folder, "a.wav"), Pcm(FloatArray(4 * 48_000) { sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        CurrentProject.set(app, id)
        val sink = Slow()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        pass(300)
        vm.recordPunch(t.id, 1, 1)
        assertTrue("recording", vm.audioRecording.value != null)
        val gate = CountDownLatch(1)
        waitUntil({ "the recording never ends: ${vm.notice.value}" }) { vm.takeSaving.value.also { if (it) sink.hold = gate } }
        waitUntil({ "never joined: ${vm.notice.value}" }) { sink.held }
        if (emptied) vm.clearAudioClip(t.id)
        pass(20)
        sink.hold = null
        gate.countDown()
        waitUntil({ "never ends" }) { !vm.takeSaving.value }
        pass(300)
        val now = vm.project.value.audioTracks.first { it.id == t.id }
        val takes = (listOfNotNull(now.clip) + now.otherTakes).map { it.file }.filter { it != "a.wav" }
        return takes to PendingTakes.read(store.folder(id)).map { it.file }
    }

    @Test
    fun control_aRedoneBarIsKept() = assertEquals("takes", 1, redone(emptied = false).first.size)

    @Test
    fun aRedoneBarIsNeverLostWhenTheTrackIsEmptied() {
        val (takes, pending) = redone(emptied = true)
        assertTrue("the passage sung again is nowhere: on the track $takes, kept aside $pending", takes.isNotEmpty() || pending.isNotEmpty())
    }
}
