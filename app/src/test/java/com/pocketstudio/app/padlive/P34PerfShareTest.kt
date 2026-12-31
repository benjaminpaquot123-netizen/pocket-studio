package com.pocketstudio.app.padlive

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.video.VideoExportViewModel
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot P-34: « Partager les pistes » while the song changes (S-05-4), while a new perf opens (N-05-1), and the one way to say
 * that a share is under way (S-21-7) (set-up as in [C18t05PerfTest]).
 */
@RunWith(RobolectricTestRunner::class)
class P34PerfShareTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The phone's files, whose folder answers only once [open] (off the main thread: where the pads are written). */
    private inner class SlowPhone : ContextWrapper(app) {
        val asked = CountDownLatch(1)
        val open = CountDownLatch(1)
        override fun getApplicationContext(): Context = this
        override fun getCacheDir(): File {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                asked.countDown()
                open.await(60, TimeUnit.SECONDS)
            }
            return super.getCacheDir()
        }
    }

    private val phone = SlowPhone()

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
        phone.open.countDown()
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

    private fun settleShort() = repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun RhythmViewModel.stems() = padLive.perf.stems.value

    /** The pads of the perf being written, held there. */
    private fun writing(vm: RhythmViewModel) {
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(phone)
        waitFor("the pads being written") { phone.asked.count == 0L }
        assertTrue("${vm.stems()}", vm.stems() is PerfStemsUi.Running)
    }

    private fun written(vm: RhythmViewModel) {
        phone.open.countDown()
        waitFor("the end of the writing") { !vm.padLive.perf.busy }
        settleShort()
    }

    private fun newPerf(vm: RhythmViewModel) {
        val before = PerfExport.takeOf(vm.project.value)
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
        waitFor("the new perf's pads") { PerfExport.takeOf(vm.project.value).let { it != null && it != before } }
        settleShort()
    }

    // --- S-05-4 -------------------------------------------------------------------------------------------------------

    @Test
    fun theEndIsSaidWhenTheSongChangedMeanwhile() {
        val vm = liveWithSounds()
        take(vm)
        writing(vm)
        vm.session.edit { p -> p.copy(song = p.song + p.song.last()) }
        settleShort()
        assertTrue("still written, still said: ${vm.stems()}", vm.stems() is PerfStemsUi.Running)
        written(vm)
        assertTrue("the end: ${vm.stems()}", vm.stems() is PerfStemsUi.Done)
        vm.session.edit { p -> p.copy(song = p.song + p.song.last()) }
        settleShort()
        assertTrue("read at one's own pace: ${vm.stems()}", vm.stems() is PerfStemsUi.Done)
    }

    // --- N-05-1 -------------------------------------------------------------------------------------------------------

    @Test
    fun theSheetOfANewPerfDoesNotShowTheWritingOfTheOld() {
        val vm = liveWithSounds()
        take(vm)
        writing(vm)
        newPerf(vm)
        assertTrue("the new perf's sheet: ${vm.stems()}", vm.stems() is PerfStemsUi.Idle)
        written(vm)
        assertTrue("nor its end: ${vm.stems()}", vm.stems() is PerfStemsUi.Idle)
    }

    @Test
    fun theNewPerfSharedMeanwhileIsAnswered() {
        val vm = liveWithSounds()
        take(vm)
        writing(vm)
        newPerf(vm)
        vm.padLive.perf.shareStems(app)
        assertEquals(PerfStemsUi.Failed(UNDER_WAY), vm.stems())
        vm.padLive.perf.reset()  // the sheet closed: what it said goes
        assertTrue("closed: ${vm.stems()}", vm.stems() is PerfStemsUi.Idle)
        written(vm)
        vm.padLive.perf.shareStems(app)
        waitFor("the new perf's files") { vm.stems() is PerfStemsUi.Done }
        assertEquals("its own pads", PerfExport.takeOf(vm.project.value)!!.pads.size, (vm.stems() as PerfStemsUi.Done).files.size)
    }

    @Test
    fun theOldPerfBackByUndoShowsItsWritingAgain() {
        val vm = liveWithSounds()
        take(vm)
        val first = PerfExport.takeOf(vm.project.value)
        writing(vm)
        newPerf(vm)
        vm.undo()
        settleShort()
        assertEquals("the first perf again", first, PerfExport.takeOf(vm.project.value))
        assertTrue("its writing: ${vm.stems()}", vm.stems() is PerfStemsUi.Running)
        written(vm)
        assertTrue("its end: ${vm.stems()}", vm.stems() is PerfStemsUi.Done)
    }

    // --- S-21-7 -------------------------------------------------------------------------------------------------------

    @Test
    fun aShareUnderWayIsSaidTheSameEverywhere() {
        val vm = liveWithSounds()
        take(vm)
        writing(vm)
        val video = VideoExportViewModel(app)
        video.start(vm)
        assertEquals("the video's sheet", UNDER_WAY, video.state.value.error)
        vm.padLive.perf.cancel()
        vm.padLive.perf.shareStems(app)
        assertEquals("the perf's sheet", PerfStemsUi.Failed(UNDER_WAY), vm.stems())
    }

    private companion object {
        const val UNDER_WAY = "Un partage est déjà en cours : attends qu'il finisse."
    }
}
