package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.PadBounce
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.ExportRun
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
/** CHERCHE-18, zone « fichiers »: « Partager ma perf », red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersPerfTest {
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

    /** One pad's sound gone from the phone: the files made leave, and the missing pad is said. */
    @Test
    fun aPadWhoseSoundIsGoneIsSaid() {
        val vm = liveWithSounds()
        take(vm)
        val record = PerfExport.takeOf(vm.project.value)!!
        assertEquals("two pads played", 2, record.pads.size)
        val gone = record.clips[record.pads.last()]!!.file
        assertTrue("the sound was there", app.filesDir.walk().filter { it.name == gone }.toList().onEach { it.delete() }.isNotEmpty())
        var shared: List<File>? = null
        val before = vm.notice.value
        vm.padLive.perf.shareForTest = { shared = it }
        vm.padLive.perf.shareStems(app)
        waitFor("the separate files") { shared != null || vm.padLive.perf.stems.value is PerfStemsUi.Failed }
        val state = vm.padLive.perf.stems.value
        // One file for two pads: « C'est prêt (fichiers : 1) » and nothing else would hide it.
        val said = listOfNotNull((state as? PerfStemsUi.Failed)?.message, vm.notice.value.takeIf { it != before }, vm.padLive.perf.missingSaid(state)).joinToString()
        assertTrue("one file of two, not a word: $state $said", shared?.size == 2 || said.isNotBlank())
    }

    /** Whatever the fixed state may hold about a pad left out: any other field than the files and the folder. */
    private fun PerfShare.missingSaid(state: PerfStemsUi): String? =
        state.javaClass.declaredFields.filter { it.name !in setOf("files", "inMusic", "\$stable") && !java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .joinToString { it.isAccessible = true; "${it.name}=${it.get(state)}" }.ifBlank { null }

    /** The pads' files are being written: « Partager mon morceau » waits or refuses, it never takes their notification. */
    @Test
    fun aSongExportNeverTakesTheNotificationOfThePadsFiles() {
        val vm = liveWithSounds()
        take(vm)
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(app)
        val first = ExportRun.state.value!!.title
        // The sheet closed, « Partager » touched in the song meanwhile.
        vm.shareSong(ExportFormat.Wav)
        val now = ExportRun.state.value?.title
        assertTrue("pads still being written", vm.padLive.perf.stems.value is PerfStemsUi.Running)
        assertEquals("the notification and its « Annuler » are now the other export's", first, now)
    }
}
