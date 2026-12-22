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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** CHERCHE-18, zone live: the pads of a take the app could not finish, and those of a take replaced by another. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveCoupeeTest {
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

    /** The reference: ended by its button, the take has its pads. */
    @Test
    fun aTakeEndedByItsButtonKeepsItsPads() {
        val vm = ready()
        recordUpTo80(vm, taps)
        vm.togglePerformance()
        settle { hasPads(vm.project.value) }
        assertTrue(hasPads(vm.project.value))
    }

    @Test
    fun aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo() {
        val vm = ready()
        recordUpTo80(vm, taps)
        val parts = vm.project.value.song.size
        vm.keepTakeJournalForTest()  // what the app keeps while it records
        kotlinx.coroutines.runBlocking { vm.flushNow() }
        // The app killed, then opened again on the same project.
        val again = RhythmViewModel(app)
        try {
            settle { again.notice.value != null }
            val said = again.notice.value.orEmpty()
            assertTrue("the take is back in the song ($parts parts before): $said", said.contains("prise Live"))
            var tries = 0
            settle { hasPads(again.project.value) || ++tries > 100 }
            assertTrue("no pads and not a word of them: « $said »", hasPads(again.project.value) || said.contains("pad", ignoreCase = true))
        } finally {
            again.stop()
        }
    }

    /** « Nouvelle version »: the second take replaces the first; its pads are the first's no more. */
    @Test
    fun aNewVersionWithoutPadsDoesNotPlayThePadsOfTheTakeBefore() {
        val vm = ready()
        recordUpTo80(vm, taps)
        vm.togglePerformance()
        settle { hasPads(vm.project.value) }
        assertTrue("first take", hasPads(vm.project.value))
        if (vm.transport.value.playing) vm.togglePlay()
        shadowOf(Looper.getMainLooper()).idle()
        sink.clock = -1
        sink.mark = -1
        recordUpTo80(vm, emptyList())
        vm.togglePerformance()
        assertTrue("second take: ${vm.take.value}", vm.take.value is TakeUi.Done)
        var tries = 0
        settle { ++tries > 50 }
        assertEquals("pads of the first take in the second", emptyList<String>(), vm.project.value.audioTracks.filter { it.name == "Pads live" && it.clip?.song == true }.map { it.name })
    }

    /** « Versions du morceau »: the song from before the take comes back without the take's pads. */
    @Test
    fun theVersionBeforeATakeComesBackWithoutItsPads() {
        val vm = ready()
        recordUpTo80(vm, taps)
        vm.togglePerformance()
        settle { hasPads(vm.project.value) }
        vm.restoreSongVersion(0)
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse("the take's pads play over the song it replaced", vm.project.value.audioTracks.any { it.name == "Pads live" && it.clip?.song == true })
    }
}
