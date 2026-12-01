package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveStarter
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Tour 11, T5-Ca-1 (tour 5, seat C/a #1-2: Pad Live's pads empty a few seconds after « Défis » was opened, the screen
 * saying « Préparation des pads prêts à jouer… »). Settled without the bench: while the ready-to-play set is being made
 * the app says so, and the pads are there as soon as its sounds are made. The seconds are the time the sounds take to
 * be made: on the bench, its stand-in waits out a starter its engine cannot render, then makes its own (verdict: banc).
 */
@RunWith(RobolectricTestRunner::class)
class Tour11R2StarterVerdictTest {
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
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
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

    private fun idleUntil(ms: Long, done: () -> Boolean) {
        val until = System.currentTimeMillis() + ms
        while (!done() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun sounds(): Map<Int, Pair<Pcm, Int>> = LiveStarter.PADS.indices.associateWith { i ->
        val pad = LiveStarter.PADS[i]
        val frames = if (pad.oneShot) 4_800 else 48_000
        Pcm(FloatArray(frames * 2) { k -> 0.2f * kotlin.math.sin(k * 0.01f) }, 2, 48_000) to (if (pad.oneShot) 1 else pad.beats)
    }

    @Test
    fun theAppSaysItPreparesThePadsThenFillsThemAsSoonAsTheSoundsAreMade() {
        val vm = RhythmViewModel(app)
        assertTrue("a fresh project wants its ready-to-play pads", LiveStarter.wanted(vm.project.value))
        val made = CompletableDeferred<Unit>()
        vm.fillLiveStarter { _ -> made.await(); sounds() }
        idleUntil(2_000) { vm.liveStarting.value }
        assertTrue("while the sounds are made, the app says it prepares the pads", vm.liveStarting.value)
        assertEquals("no pad filled before its sound exists", null, vm.project.value.live.at(4))
        made.complete(Unit)
        val at = System.currentTimeMillis()
        idleUntil(10_000) { vm.project.value.live.at(4) != null && !vm.liveStarting.value }
        assertTrue("the pads are filled as soon as the sounds are made", vm.project.value.live.at(4) != null)
        assertFalse("and the preparing line goes", vm.liveStarting.value)
        assertTrue("within a moment (${System.currentTimeMillis() - at} ms)", System.currentTimeMillis() - at < 3_000)
    }
}
