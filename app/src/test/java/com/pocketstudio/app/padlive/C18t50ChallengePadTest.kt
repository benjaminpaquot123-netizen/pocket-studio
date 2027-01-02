package com.pocketstudio.app.padlive

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot C18T-50, C18-live-52: « Si je vide un pad du défi, l'appli refait le défi ou me dit quoi faire. »
 */
@RunWith(RobolectricTestRunner::class)
class C18t50ChallengePadTest {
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

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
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

    private fun twoClaps() = live(pads = arrayOf(8 to LiveClip("c.wav", "Clap", 1, oneShot = true), 9 to LiveClip("d.wav", "Clap", 1, oneShot = true)))

    /** The challenge's try started, its hits not yet played. */
    private fun trying(vm: RhythmViewModel): PadChallenge.Challenge {
        val ctl = vm.padLive.challenge
        ctl.open(1)
        val c = (ctl.ui.value as ChallengeUi.Ready).c
        ctl.yourTurn()
        return c
    }

    private fun play(vm: RhythmViewModel, c: PadChallenge.Challenge) {
        vm.padLive.challenge.refresh() // what Pad Live's screen calls when the pads change
        c.hits.forEach { h ->
            vm.padLive.touch(h.pad, true)
            vm.padLive.touch(h.pad, false)
        }
    }

    /** Witness: with its pads left alone, the try ends once every hit is touched. */
    @Test
    fun aChallengeWithItsPadsEnds() {
        val vm = twoClaps()
        play(vm, trying(vm))
        assertTrue("${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value is ChallengeUi.Done)
    }

    /** A pad the challenge does not use changes: the try goes on. */
    @Test
    fun anotherPadEmptiedLeavesTheTryAlone() {
        val vm = live(pads = arrayOf(0 to LiveClip("l.wav", "Boucle", 4), 8 to LiveClip("c.wav", "Clap", 1, oneShot = true), 9 to LiveClip("d.wav", "Clap", 1, oneShot = true)))
        val c = trying(vm)
        vm.clearLive(0)
        vm.padLive.challenge.refresh()
        assertTrue("${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value is ChallengeUi.YourTurn)
        play(vm, c)
        assertTrue("${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value is ChallengeUi.Done)
    }

    /** C18-live-52: the pad of the challenge emptied during the try: the challenge no longer asks for a pad that does not answer. */
    @Test
    fun aChallengePadEmptiedDoesNotLeaveAnEndlessTry() {
        val vm = twoClaps()
        val c = trying(vm)
        vm.clearLive(c.hits.first().pad)
        play(vm, c)
        assertTrue("every hit touched, still waiting: ${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value !is ChallengeUi.YourTurn)
    }
}
