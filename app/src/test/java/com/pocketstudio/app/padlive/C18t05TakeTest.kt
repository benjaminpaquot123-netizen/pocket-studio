package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-05: « Enregistrer ce que je joue », the take kept whole, counted and placed (C18-live-75 to 78, 85, V1-098). */
@RunWith(RobolectricTestRunner::class)
class C18t05TakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private class Recorder(@Volatile var frames: Int) : ResampleSource {
        @Volatile var state = 0
        var refuse = false
        override fun start(seconds: Int): Long { state = 0; return if (refuse) 0L else 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    private fun record(vm: RhythmViewModel, recorder: Recorder) {
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** Sixteen bars of 5/4: the pad loops over all of them. */
    @Test
    fun aLongTakeInFiveKeepsAllItsBars() {
        val recorder = Recorder(Math.round(16 * 5 * 60.0 / 200.0 * 48_000).toInt())
        val vm = live(bpm = 200.0, beats = 5)
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        val bars = (vm.padLive.played.ui.value as PlayedTakeUi.Done).bars
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("on its pad") { vm.project.value.live.at(0) != null }
        assertEquals("$bars bars of 5 beats", bars * 5, vm.project.value.live.at(0)!!.beats)
    }

    /** Slow tempo, never pressed again: the full minute ends the take in mid-bar; the bar begun is left out, not looped with a hole. */
    @Test
    fun aTakeEndedByTheFullMinuteKeepsWholeBarsOnly() {
        val recorder = Recorder(61 * 48_000)
        val vm = live(bpm = 50.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        recorder.state = 2  // the buffer is full: the engine ends the take by itself
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        val bars = (vm.padLive.played.ui.value as PlayedTakeUi.Done).bars
        assertEquals("$bars bars said: as many frames of sound", bars * 230_400, vm.padLive.played.takeForTest!!.frames)
    }

    /** The tempo changed between the take's end and nothing else: a take is counted at the tempo it was played at. */
    @Test
    fun aTempoChangedDuringTheTakeDoesNotMiscountIt() {
        val recorder = Recorder(Math.round(4 * 4 * 60.0 / 100.0 * 48_000).toInt())
        val vm = live(bpm = 100.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.setTempo(150.0)
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals("four bars played at 100", PlayedTakeUi.Done(4), vm.padLive.played.ui.value)
    }

    /** The phone full: the take is said lost or kept, never a crash, and it can be placed again. */
    @Test
    fun aFullPhoneDoesNotLoseTheTake() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        val samples = File(File(File(app.filesDir, "projects"), vm.projectId), "samples")
        samples.deleteRecursively()
        samples.parentFile?.mkdirs()
        samples.writeText("not a folder")
        // An error left to viewModelScope closes the app on a phone (no handler there): caught here on the job itself.
        val before = vm.viewModelScope.coroutineContext.job.children.toSet()
        var error: Throwable? = null
        vm.padLive.played.placeOnPad()
        (vm.viewModelScope.coroutineContext.job.children.toSet() - before).forEach { it.invokeOnCompletion { e -> if (e != null) error = e } }
        runCatching { waitFor("the write ended") { error != null || vm.project.value.live.at(0) != null || vm.padLive.played.message.value != null } }
        assertEquals("the app closes on this error, nothing said; the take: ${vm.padLive.played.ui.value}, kept ${vm.padLive.played.takeForTest != null}", null, error)
        assertTrue("the take still waits for a place: ${vm.padLive.played.ui.value}", vm.padLive.played.ui.value is PlayedTakeUi.Done)
    }

    /** Two takes put in bricks: two names. */
    @Test
    fun twoTakesInBricksHaveTwoNames() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        repeat(2) { i ->
            record(vm, recorder)
            assertTrue(vm.padLive.played.placeInBrick())
            waitFor("take ${i + 1} in its brick") { vm.project.value.audioTracks.count { it.clip != null } == i + 1 }
            settle()
        }
        val names = vm.project.value.audioTracks.mapNotNull { it.clip?.name }
        assertEquals("$names", names.size, names.toSet().size)
    }

    /** V1-098: a set of a minute never pressed again: the limit is said while the take still runs. */
    @Test
    fun theLimitIsSaidBeforeTheTakeStops() {
        val recorder = Recorder(20 * 48_000)
        val vm = live(bpm = 60.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        settle()
        assertEquals("twenty seconds in, nothing to say", null, vm.padLive.played.message.value)
        recorder.frames = 54 * 48_000
        settle()
        assertTrue("still running: ${vm.padLive.played.ui.value}", vm.padLive.played.ui.value is PlayedTakeUi.Recording)
        val said = vm.padLive.played.message.value
        assertTrue("the limit before the stop: $said", said != null && "mesures au plus : 15" in said)
        vm.padLive.played.messageShown()
        settle()
        assertEquals("said once", null, vm.padLive.played.message.value)
        recorder.state = 2
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    /** In five beats a pad holds twelve bars: the limit said is that one. */
    @Test
    fun theLimitSaidInFiveIsWhatAPadHolds() {
        val recorder = Recorder(Math.round(11 * 5 * 60.0 / 200.0 * 48_000).toInt())
        val vm = live(bpm = 200.0, beats = 5)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        settle()
        val said = vm.padLive.played.message.value
        assertTrue("$said", said != null && "mesures au plus : 12" in said)
        recorder.state = 2
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    /** Two bars at 100 then two at 150: four bars, all their sound, looping at a tempo that fits it. */
    @Test
    fun aTempoChangedHalfwayStillGivesFourBars() {
        val two = Math.round(2 * 4 * 60.0 / 100.0 * 48_000).toInt()
        val all = two + Math.round(2 * 4 * 60.0 / 150.0 * 48_000).toInt()
        val recorder = Recorder(two)
        val vm = live(bpm = 100.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.setTempo(150.0)
        settle()
        recorder.frames = all
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals(PlayedTakeUi.Done(4), vm.padLive.played.ui.value)
        assertEquals("nothing cut", all, vm.padLive.played.takeForTest!!.frames)
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("on its pad") { vm.project.value.live.at(0) != null }
        val clip = vm.project.value.live.at(0)!!
        assertEquals(16, clip.beats)
        assertEquals("its beats fill its sound", all / 48_000.0, clip.beats * 60.0 / clip.bpm, 0.01)
    }

    /** The tempo pushed up during the take: it ends once the pad's bars are full, not a minute later. */
    @Test
    fun aFasterTempoEndsTheTakeAtItsLastBar() {
        val recorder = Recorder(48_000)
        val vm = live(bpm = 100.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.setTempo(200.0)
        settle()
        recorder.frames = 22 * 48_000
        waitFor("the take, not stopped by hand") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals(PlayedTakeUi.Done(16), vm.padLive.played.ui.value)
    }

    /** The same full phone for « dans une brique »: the take waits again, in the same words. */
    @Test
    fun aFullPhoneDoesNotLoseTheTakePutInABrick() {
        val recorder = Recorder(4 * 4 * 48_000 / 2)
        val vm = live(bpm = 120.0)
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        vm.padLive.played.messageShown()
        val samples = File(File(File(app.filesDir, "projects"), vm.projectId), "samples")
        samples.deleteRecursively()
        samples.parentFile?.mkdirs()
        samples.writeText("not a folder")
        assertTrue(vm.padLive.played.placeInBrick())
        waitFor("said") { vm.padLive.played.message.value?.contains("gardée") == true }
        assertEquals(PlayedTakeUi.Done(4), vm.padLive.played.ui.value)
        assertTrue(vm.project.value.audioTracks.none { it.clip != null })
    }

    /** The eight audio tracks taken: the take waits, and the reason said is that one, not a full phone. */
    @Test
    fun noTrackLeftIsSaidAsItIs() {
        val recorder = Recorder(4 * 4 * 48_000 / 2)
        val vm = live(bpm = 120.0)
        vm.session.edit { p -> p.copy(audioTracks = (0 until AudioTrack.MAX).map { AudioTrack(it, "Piste $it", clip = AudioClip("s$it.wav", "s$it", 2.0)) }) }
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        assertTrue(vm.padLive.played.placeInBrick())
        waitFor("the take back") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals("Les huit pistes audio sont prises : vide-en une pour poser ce son.", vm.padLive.played.message.value)
        assertEquals("in its sheet too", vm.padLive.played.message.value, vm.padLive.played.unwritten.value)
    }

    /** Armed at 60, played at 120: a pad's sixteen bars are full after 32 seconds, the take ends there. */
    @Test
    fun aTempoRaisedWhileArmedEndsTheTakeAtItsLastBar() {
        val recorder = Recorder(20 * 48_000)
        val vm = live(bpm = 60.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        vm.setTempo(120.0)
        settle()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        recorder.frames = Math.round(32.1 * 48_000).toInt()
        waitFor("the take, not stopped by hand") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals(PlayedTakeUi.Done(16), vm.padLive.played.ui.value)
    }

    /** Armed at 120 (33 seconds asked of the engine), played at 60: the stop that comes at 33 seconds is said before. */
    @Test
    fun theLimitIsSaidWhenTheTempoIsLoweredWhileArmed() {
        val recorder = Recorder(10 * 48_000)
        val vm = live(bpm = 120.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        vm.setTempo(60.0)
        settle()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        settle()
        assertEquals("ten seconds in, nothing to say", null, vm.padLive.played.message.value)
        recorder.frames = 27 * 48_000
        settle()
        val said = vm.padLive.played.message.value
        assertTrue("the limit before the stop: $said", said != null && "mesures au plus : 8" in said)
        recorder.state = 2
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }
}
