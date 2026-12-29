package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/**
 * Lot C18T-N10, point 3: « L'appli est tuée en pleine prise avec deux pads joués, un des deux fichiers est illisible : à la
 * réouverture, l'appli dit qu'il manque un pad. » (bench of [C18t20LiveCoupeeTest])
 */
@RunWith(RobolectricTestRunner::class)
class C18tN10PadManquantTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null
    private val sink = Silent()

    @After
    fun noEngine() {
        vmUnderTest?.let {
            it.livePadsSoundingForTest = emptySet()
            it.stop()
            // A take still running ends here, and its pads are written: the fake engine stays until they are.
            settle { it.sampleTask.value !is com.pocketstudio.app.rhythm.SampleTask.Busy }
        }
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun settle(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun hasPads(p: Project) = p.audioTracks.any { it.name == "Pads live" }

    /** Two parts and two pads with real sounds, the song stopped. */
    private fun ready(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        shadowOf(Looper.getMainLooper()).idle()
        return vm
    }

    /** A take recording up to step 80, [taps] (step to pad) played in it. */
    private fun recordUpTo80(vm: RhythmViewModel, taps: List<Pair<Int, Int>>) {
        if (!vm.transport.value.playing) vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        taps.forEach { (at, pad) ->
            sink.clock = at
            vm.toggleLive(pad)
        }
        sink.clock = 80
    }

    private val taps = listOf(17 to 0, 18 to 1, 40 to 0, 50 to 0)

    /** The take cut by the app's end, the files of [broken] pads unreadable, then the app opened again: what is said. */
    private fun saidAfter(vararg broken: Int): Pair<String, Project> {
        val vm = ready()
        recordUpTo80(vm, taps)
        vm.keepTakeJournalForTest()
        kotlinx.coroutines.runBlocking { vm.flushNow() }
        for (pad in broken) {
            val name = vm.project.value.live.at(pad)!!.file
            val file = File(app.filesDir, "projects").walkTopDown().first { it.name == name }
            file.writeBytes(ByteArray(40) { 7 })
        }
        val again = RhythmViewModel(app)
        try {
            settle { again.notice.value != null }
            return again.notice.value.orEmpty() to again.project.value
        } finally {
            again.stop()
        }
    }

    @Test
    fun aPadThatCannotBeReadIsSaidMissing() {
        val (said, p) = saidAfter(1)
        assertTrue("control: the take is back: $said", "prise Live" in said)
        assertTrue("control: the other pad is there: $said", hasPads(p))
        assertTrue("not a word of the missing pad: $said", "manque" in said && "pad" in said)
    }

    /** Control: both there, nothing is missing. */
    @Test
    fun control_bothPadsThereNothingIsSaidMissing() {
        val (said, p) = saidAfter()
        assertTrue("control: $said", hasPads(p))
        assertFalse("said: $said", "manque" in said)
    }
}
