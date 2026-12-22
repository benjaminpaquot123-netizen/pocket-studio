package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone live: red proofs on the loops of pages B to D when the tempo moves, and on the
 * separate files of a take whose track is gone (set-up as in [PadLiveExportTest]).
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePagesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place: the sounds made, the audio clips an export installs. */
    private class Sink : CommandSink {
        private var next = 1L
        val created = HashMap<Long, Int>()
        val exportClips = ArrayList<Long>()
        /** Every live pad a sound was handed to, as they come. */
        val livePads = java.util.concurrent.CopyOnWriteArrayList<Int>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.LiveClip) livePads += index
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

    /** Two seconds of the app's clock, with real time in between for the work done in the background. */
    private fun settle() = repeat(40) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(25)
    }

    /** A loop at 113 BPM alone on [pad], then the tempo set to 130: is the pad handed its sound again? */
    private fun handedAgainAfterATempoChange(pad: Int): Boolean {
        val vm = RhythmViewModel(app)
        vm.session.edit { p -> p.copy(tempoBpm = 120.0, live = com.pocketstudio.model.LivePads()) }
        val seconds = 8 * 60.0 / 113
        assertTrue(vm.placeOnLivePad(pad, Pcm(FloatArray((seconds * 48_000).toInt() * 2) { k -> 0.3f * kotlin.math.sin(k * 0.01f) }, 2, 48_000), "Boucle", known = 113.0))
        waitFor("the loop on its pad") { vm.project.value.live.at(pad) != null && vm.sampleTask.value == SampleTask.Idle }
        assertTrue("it follows the tempo", vm.project.value.live.at(pad)!!.follows)
        // Its first copy handed over (made in the background: a busy machine makes it late), and quiet since.
        waitFor("the loop's first sound in the engine") { pad in sink.livePads }
        settle()
        sink.livePads.clear()
        vm.setTempo(130.0)
        settle()
        return pad in sink.livePads
    }

    /** Witness: page A's loop is refitted. */
    @Test
    fun aLoopOnPageAIsRefittedWhenTheTempoMoves() {
        assertTrue(handedAgainAfterATempoChange(0))
    }

    @Test
    fun aLoopOnPageBIsRefittedWhenTheTempoMoves() {
        assertTrue("B1 keeps the copy made for the old tempo", handedAgainAfterATempoChange(16))
    }

    /** The take's track deleted: nothing to share. Then a sound of another kind takes its number. */
    @Test
    fun aTakeWhoseTrackIsGoneIsNotSharedOnceAnotherSoundTakesItsNumber() {
        val vm = liveWithSounds()
        take(vm)
        val track = PerfExport.takeOf(vm.project.value)!!.track
        vm.removeAudioTrack(track)
        assertNull("its track gone, no separate files", PerfExport.takeOf(vm.project.value))
        vm.placeOnAudioTrack(Pcm(FloatArray(2 * 48_000) { k -> 0.2f * kotlin.math.sin(k * 0.02f) }, 2, 48_000), "Voix")
        waitFor("the new sound on a track") { vm.project.value.audioTracks.any { it.clip != null } && vm.sampleTask.value == SampleTask.Idle }
        val record = PerfExport.takeOf(vm.project.value)
        val names = vm.project.value.audioTracks.map { it.name to it.clip?.name }
        assertNull("the pads of a deleted take are offered again (tracks: $names)", record)
    }
}
