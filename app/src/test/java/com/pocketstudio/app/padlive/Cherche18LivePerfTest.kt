package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.PadBounce
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.abs
/** CHERCHE-18, zone live: red proofs on « Partager ma perf » (set-up as in [PerfStemsStripVolumeTest]). */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePerfTest {
    private val app: Application = ApplicationProvider.getApplicationContext()


    /** In the engine's place: the sounds made, the audio clips an export installs. */
    private class Sink : CommandSink {
        private var next = 1L
        val created = HashMap<Long, Int>()
        val exportClips = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target != 0L && kind == CommandSink.Install.AudioClip && sample != 0L) exportClips += sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++.also { created[it] = data.size }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 96_000).toLong() / 2
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        /** The transport's step (sixteenths since ▶) and where the engine marked the take's start. */
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
    }

    private val sink = Sink()

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }
    /** A « Live » project with two pads whose sounds are on disk: a loop (A1) and a hit (A9) with a « Fin ». */
    private fun liveWithSounds(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        var files: Pair<String, String>? = null
        vm.viewModelScope.launch {
            val loop = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 24_000) { k -> 0.3f * kotlin.math.sin(k * 0.01f) }, 2, 48_000), "Basse") }
            val hit = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 12_000) { k -> 0.5f * kotlin.math.exp(-k / 9000f) }, 2, 48_000), "Klaxon") }
            vm.padSamples.register(loop.second)
            vm.padSamples.register(hit.second)
            files = loop.first.file to hit.first.file
        }
        waitFor("the pads' sounds") { files != null }
        vm.session.edit { p ->
            PadLive.newProject().let { n ->
                p.copy(
                    name = "Ma soirée", tempoBpm = 120.0, padLive = PadLiveSet(home = true),
                    live = n.live.withAt(0, LiveClip(files!!.first, "Basse", 4)).withAt(8, LiveClip(files!!.second, "Klaxon", 1, oneShot = true, release = 0.3f)),
                )
            }
        }
        return vm
    }

    /** ● REC, the loop and the hit played, Fin: the take written, its pads kept on their track. */
    private fun take(vm: RhythmViewModel) {
        vm.togglePlay()
        sink.step = 5
        vm.togglePerformance()
        sink.step = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.step = 18
        vm.toggleLive(0)  // a loop: waits for its bar line (step 32)
        sink.step = 36
        vm.toggleLive(8)  // a hit: on its beat (step 36)
        sink.step = 40
        vm.toggleLive(0)  // the loop stopped
        sink.step = 60
        vm.togglePerformance()  // ends at the bar line after: 64
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        waitFor("the pads' track") { vm.project.value.padLive.take != null }
    }

    /** A pad whose sound is lost: the sheet does not say « C'est prêt » as if nothing were missing. */
    @Test
    fun aPadWithoutItsSoundIsNamed() {
        val vm = liveWithSounds()
        take(vm)
        val record = PerfExport.takeOf(vm.project.value)!!
        val lost = record.clips[record.pads.last()]!!.file
        val file = File(app.filesDir, "projects").walk().first { it.isFile && it.name == lost }
        assertTrue(file.delete())
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(app)
        waitFor("the end") { vm.padLive.perf.stems.value.let { it is PerfStemsUi.Done || it is PerfStemsUi.Failed } }
        val end = vm.padLive.perf.stems.value
        assertTrue("${record.pads.size} pads played, said: ${(end as? PerfStemsUi.Done)?.files?.size ?: end}", end !is PerfStemsUi.Done || end.files.size == record.pads.size)
    }

    /** The files of the first perf, ready while the sheet was closed, are not shown as those of the next one. */
    @Test
    fun aNewPerfDoesNotShowTheFilesOfTheOld() {
        val vm = liveWithSounds()
        take(vm)
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(app)
        vm.padLive.perf.reset()  // the sheet closed while they are written
        waitFor("the files") { vm.padLive.perf.stems.value is PerfStemsUi.Done }
        sink.step = 80
        vm.padLive.record { vm.togglePerformance() }
        sink.step = 96
        sink.mark = 96
        vm.tickPerformance()
        sink.step = 100
        vm.toggleLive(8)
        sink.step = 110
        vm.padLive.record { vm.togglePerformance() }
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        settleShort()
        assertTrue("the sheet of the new perf: ${vm.padLive.perf.stems.value}", vm.padLive.perf.stems.value is PerfStemsUi.Idle)
    }

    /** Two perfs in a row: « Perf gardée · 0:08 » says the length of the one just played. */
    @Test
    fun aSecondPerfSaysItsOwnLength() {
        val vm = liveWithSounds()
        take(vm)
        val first = perfSeconds(vm.project.value)
        sink.step = 80
        vm.padLive.record { vm.togglePerformance() }
        sink.step = 96
        sink.mark = 96
        vm.tickPerformance()
        sink.step = 100
        vm.toggleLive(8)
        sink.step = 110
        vm.padLive.record { vm.togglePerformance() }
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        // One bar at 120 BPM: 2 s.
        assertEquals("first perf $first s, the second one bar", 2, perfSeconds(vm.project.value))
    }

    /** A loop of another tempo is stretched to the song's live: in the take's « Pads live » too, its beats stay on the beat. */
    @Test
    fun aLoopOfAnotherTempoStaysOnTheBeatInTheTake() {
        val vm = liveWithSounds()
        val own = 90.0
        val beat = (60.0 / own * 48_000).toInt()
        // Four beats at 90 BPM, a burst on the third one only; the song is at 120.
        val (sample, prepared) = vm.padSamples.add(Pcm(FloatArray(beat * 4) { k -> if (k - 2 * beat in 0 until 480) 0.8f else 0f }, 1, 48_000), "Boucle")
        vm.padSamples.register(prepared)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip(sample.file, "Boucle", 4, bpm = own))) }
        assertTrue("stretched live", vm.project.value.live.at(0)!!.follows)
        vm.togglePlay()
        sink.step = 5
        vm.togglePerformance()
        sink.step = 16
        sink.mark = 16
        vm.tickPerformance()
        sink.step = 18
        vm.toggleLive(0)  // on the bar line, step 32
        sink.step = 48
        vm.toggleLive(0)  // its four beats played
        sink.step = 60
        vm.togglePerformance()
        waitFor("the pads' track") { vm.project.value.padLive.take != null }
        val p = vm.project.value
        val record = PerfExport.takeOf(p)!!
        val whole = vm.padSamples.read(p.audioTracks.first { it.id == record.track }.clip!!.file)
        // The take starts at step 16 and the loop at step 32 (beat 4 of the take): its third beat is beat 6.
        val hit = (0 until whole.frames).firstOrNull { abs(whole.data[it * whole.channels]) > 0.2f } ?: error("nothing heard: $record")
        assertEquals("the third beat of the loop, in beats of the take", 6.0, hit / 24_000.0, 0.1)
    }

    private fun settleShort() = repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    /** The phone full while the pads' files are written: said in French words, not the system's own line. */
    @Test
    fun aFullPhoneIsSaidInWords() {
        val vm = liveWithSounds()
        take(vm)
        val exports = File(app.cacheDir, "exports")
        exports.deleteRecursively()
        exports.writeText("not a folder")
        try {
            vm.padLive.perf.shareForTest = {}
            vm.padLive.perf.shareStems(app)
            waitFor("the end") { vm.padLive.perf.stems.value.let { it is PerfStemsUi.Done || it is PerfStemsUi.Failed } }
            val said = (vm.padLive.perf.stems.value as PerfStemsUi.Failed).message
            assertTrue("said: $said", "/" !in said && "java" !in said)
        } finally {
            exports.delete()
        }
    }
}
