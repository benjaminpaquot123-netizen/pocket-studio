package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import kotlin.math.PI
import kotlin.math.sin

/** C18-rythme-94: a sound placed while a kit is being made leaves the kit its sounds. */
@RunWith(RobolectricTestRunner::class)
class C18t72KitSoundTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** An engine that makes no sound. */
    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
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
        val id = "c18t72k-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun tone(hz: Double, frames: Int = 4800) = Pcm(FloatArray(frames) { (0.4 * sin(2 * PI * hz * it / 48_000)).toFloat() }, 1, 48_000)

    /** A kit of two sounds being prepared, the first one ready; with or without another sound put on a track meanwhile. */
    private fun kitWhile(other: Boolean) {
        val vm = open(Project())
        val gate = CountDownLatch(1)
        val calls = java.util.concurrent.atomic.AtomicInteger()
        vm.tutoKitDecodeForTest = {
            if (calls.incrementAndGet() == 1) tone(100.0) else { gate.await(); tone(300.0) }
        }
        var ok: Boolean? = null
        val sounds = linkedMapOf(0 to Triple("p", "K", PackSound("a.flac", "Kick", "A")), 2 to Triple("p", "K", PackSound("b.flac", "Snare", "B")))
        vm.loadTutoKit(sounds) { ok = it }
        try {
            waitUntil({ "the first sound never came" }) { calls.get() >= 2 }
            pass(100)
            if (other) {
                assertTrue("taken", vm.useAsTrackSound(tone(220.0, 48_000), "Voix"))
                waitUntil({ "the track never got its sound" }) { vm.project.value.instrumentTracks.first().sampled?.file != null }
                pass(200)
            }
        } finally {
            gate.countDown()
        }
        waitUntil({ "the kit never came" }) { ok != null }
        pass(200)
        assertEquals(true, ok)
        val file = vm.project.value.drums.lanes[0].sample!!.file
        assertTrue("the kick's pad has a name and no sound", file in vm.sampleInfo.value)
    }

    /** Sounds being prepared, another one placed meanwhile: the first ones are still there at the end. */
    @Test
    fun aSoundPlacedMeanwhileDoesNotSilenceTheKitBeingMade() = kitWhile(other = true)

    @Test
    fun control_theKitMadeAloneIsHeard() = kitWhile(other = false)

    private fun sounds(now: () -> Long): PadSamples {
        NativeEngine.sink = Sink()
        return PadSamples(File(app.cacheDir, "c18t72-${System.nanoTime()}/samples"), now)
    }

    private fun PadSamples.made(seconds: Int = 1): PadSample {
        val (s, prepared) = add(Pcm(FloatArray(48_000 * seconds) { 0.1f }, 1, 48_000), "x")
        register(prepared)
        return s
    }

    /** A sound made and never placed does not stay in memory for good. */
    @Test
    fun aSoundNeverPlacedIsFreedAfterTheWait() {
        var now = 0L
        val pads = sounds { now }
        val s = pads.made()
        now = PadSamples.WAITING_MS
        pads.prune(emptySet())
        assertTrue("still waiting", pads.native(s.file) != null)
        now++
        pads.prune(emptySet())
        assertTrue("freed", pads.native(s.file) == null && s.file !in pads.info.value)
    }

    /** A sound placed, then removed, is freed at once: named by the project, or only put on a pad. */
    @Test
    fun aSoundPlacedThenRemovedIsFreedAtOnce() {
        val pads = sounds { 0L }
        val named = pads.made()
        pads.prune(setOf(named.file))
        val onPad = pads.made()
        pads.pushPads(listOf(onPad), 120.0)
        pads.prune(emptySet())
        assertTrue(pads.native(named.file) == null)
        assertTrue(pads.native(onPad.file) == null)
    }

    /** A whole clip left aside weighs too much to wait: freed at once, as before. */
    @Test
    fun aLongClipNeverPlacedIsFreedAtOnce() {
        val pads = sounds { 0L }
        val s = pads.made(seconds = 61)
        pads.prune(emptySet())
        assertTrue(pads.native(s.file) == null)
    }
}
