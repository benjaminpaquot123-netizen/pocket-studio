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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot F15, LP-03: a challenge opened while its « coup » pads were missing starts on its own once
 * the pack that brings them lands, without being closed and opened again.
 */
@RunWith(RobolectricTestRunner::class)
class F15ChallengePackTest {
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

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    /** A pack whose two sounds are « coup » pads (one-shots) on the third row. */
    private val shots = PackMaker { _, _, _ ->
        listOf(
            PackSound(PadLive.HITS_FROM, tone(), "Clap") { file -> LiveClip(file, "Clap", 1, oneShot = true) },
            PackSound(PadLive.HITS_FROM + 1, tone(), "Laser") { file -> LiveClip(file, "Laser", 1, oneShot = true) },
        )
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

    @Test
    fun theChallengeStartsOnceThePackBringsItsPads() {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.toggleForTest = {}
        vm.padLive.makerForTest = shots
        // Only a loop on page A: no « coup » pad anywhere.
        vm.session.edit { p -> p.copy(tempoBpm = 100.0, padLive = PadLiveSet(home = true), live = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4))) }
        val c = vm.padLive.challenge
        c.open()
        assertTrue("no « coup » pad yet: ${c.ui.value}", c.ui.value is ChallengeUi.NoShots || c.ui.value is ChallengeUi.Preparing)
        vm.padLive.loadPack(PadLive.PACKS.first().id) { emptyMap() }
        waitFor("the pack on the page") { vm.padLive.busy.value == null && vm.project.value.live.at(PadLive.HITS_FROM) != null }
        shadowOf(Looper.getMainLooper()).idle()
        // Nobody closes and opens the challenge again: it is ready on its own.
        assertTrue("the challenge started on its own: ${c.ui.value}", c.ui.value is ChallengeUi.Ready)
    }
}
