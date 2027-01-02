package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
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

/** The challenge's wait and a take's word, through the ViewModel (L-R3, LP-40, LP-45, LP-34). */
@RunWith(RobolectricTestRunner::class)
class RepPadliveStateTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place: the sounds made (their size) and the audio clips an export installs. */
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
    }

    private class Recorder(@Volatile var frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long = 7L
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) {
            state = 2
        }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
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

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun vm(recorder: ResampleSource? = null, beats: Int = 4) = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padLive.played.sourceForTest = recorder
        vm.session.edit { p ->
            p.copy(tempoBpm = 120.0, beatsPerBar = beats, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", beats)))
        }
    }

    /** L-R3: the challenge's kit never arrives: its « Les pads du défi arrivent… » does not stay for ever. */
    @Test
    fun aKitThatFailsEndsTheWait() {
        val vm = vm()
        vm.session.edit { p -> p.copy(live = com.pocketstudio.model.LivePads()) }
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        vm.fillLiveStarter { gate.await(); error("no kit") }
        waitFor("the kit on its way") { vm.liveStarting.value }
        vm.padLive.challenge.open()
        assertEquals(ChallengeUi.Preparing, vm.padLive.challenge.ui.value)
        gate.complete(Unit)
        waitFor("the kit given up") { !vm.liveStarting.value }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertTrue("still waiting: ${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value is ChallengeUi.NoShots)
    }

    /** L-R3: the same with a pack that fails; closed meanwhile, the challenge does not open again. */
    @Test
    fun aPackThatFailsEndsTheWaitAndAClosedChallengeStaysClosed() {
        val vm = vm()
        vm.session.edit { p -> p.copy(live = com.pocketstudio.model.LivePads()) }
        for (closed in listOf(false, true)) {
            val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
            vm.padLive.makerForTest = PackMaker { _, _, _ -> gate.await(); error("no pack") }
            vm.padLive.loadPack(PadLive.PACKS.first().id) { emptyMap() }
            waitFor("the pack on its way") { vm.padLive.busy.value != null }
            vm.padLive.challenge.open()
            assertEquals(ChallengeUi.Preparing, vm.padLive.challenge.ui.value)
            if (closed) vm.padLive.challenge.close()
            gate.complete(Unit)
            waitFor("the pack given up") { vm.padLive.busy.value == null }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
            val now = vm.padLive.challenge.ui.value
            assertTrue("closed=$closed: $now", if (closed) now == ChallengeUi.Off else now is ChallengeUi.NoShots)
        }
    }

    private fun take(vm: RhythmViewModel, recorder: Recorder) {
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    /** LP-40: the take undone, « Ta prise est sur le pad A2 » goes at once; another edit leaves it. */
    @Test
    fun undoingTheTakeEndsItsWord() {
        val recorder = Recorder(96_000)
        val vm = vm(recorder)
        take(vm, recorder)
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("the word") { vm.padLive.played.message.value != null }
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("the word stays while the take is there", vm.padLive.played.message.value != null)
        vm.undo()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(null, vm.project.value.live.at(1))
        assertEquals(null, vm.padLive.played.message.value)
    }

    /** LP-45: one bar, said the same while it records, once done and on its pad, in 4/4 and 3/4. */
    @Test
    fun oneBarIsOneBarEverywhere() {
        for (beats in listOf(4, 3)) {
            val recorder = Recorder(beats * 24_000)
            val vm = vm(recorder, beats)
            vm.padLive.played.press()
            recorder.state = 1
            waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
            assertEquals("while it records, $beats beats", PlayedTakeUi.Recording(1), vm.padLive.played.ui.value)
            vm.padLive.played.press()
            waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
            assertEquals(PlayedTakeUi.Done(1), vm.padLive.played.ui.value)
            assertTrue(vm.padLive.played.placeOnPad())
            waitFor("on its pad") { vm.project.value.live.at(1) != null }
            assertEquals(beats, vm.project.value.live.at(1)!!.beats)
        }
    }

    /** LP-34: my take renamed: one undo step, an empty name is not taken. */
    @Test
    fun aPadIsRenamedInOneUndoStep() {
        val vm = vm()
        vm.padLive.rename(0, "  Refrain ")
        assertEquals("Refrain", vm.project.value.live.at(0)!!.name)
        vm.padLive.rename(0, "   ")
        assertEquals("Refrain", vm.project.value.live.at(0)!!.name)
        vm.undo()
        assertEquals("Kick", vm.project.value.live.at(0)!!.name)
    }
}
