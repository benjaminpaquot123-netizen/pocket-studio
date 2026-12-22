package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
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

/** CHERCHE-18, zone live: another project opened while pads loop, a challenge heard while a take records. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveChangerTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { 0.1f }
    }

    private class Ears : GuideListenPlayer {
        var played = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { played++; return true }
        override fun stop() = Unit
        override fun heard(): Long = 0L
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 200) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            idle(20)
            Thread.sleep(5)
        }
    }

    private fun pad(): Int = IntArray(NativeEngine.LIVE_PADS).also { NativeEngine.clipStatesNow(it) }[0]

    /** A project whose first pad loops, in its own store (cleared: what « Morceaux » does to open another one). */
    private fun looping(owner: ViewModelStore): RhythmViewModel {
        NativeEngine.sink = BenchEngine()
        val vm = ViewModelProvider(owner, ViewModelProvider.AndroidViewModelFactory(app))[RhythmViewModel::class.java]
        idle()
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("a.wav", "Boucle", 4))) }
        NativeEngine.setClip(0, com.pocketstudio.engine.NativeSample.create(FloatArray(96_000) { 0.1f }, 1, 48_000))
        vm.toggleLive(0)
        idle()
        assertTrue("the pad loops: ${pad()}", pad() != 0)
        return vm
    }

    /** Witness: ■ silences the pad. */
    @Test
    fun stopSilencesThePad() {
        val owner = ViewModelStore()
        looping(owner).stop()
        idle()
        assertEquals(0, pad())
        owner.clear()
    }

    /** The project closed (« Morceaux », another one): its pads are silent. */
    @Test
    fun openingAnotherProjectSilencesThePads() {
        val owner = ViewModelStore()
        looping(owner)
        owner.clear()
        idle()
        assertEquals("the pad of the project left (0 off, 2 playing)", 0, pad())
    }

    /** « Écouter » of a challenge while « Enregistrer ce que je joue » records: the example is not in the take. */
    @Test
    fun aChallengesExampleIsNotRecordedInTheTake() {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            p.copy(padLive = PadLiveSet(home = true), live = PadLive.newProject().live
                .withAt(8, LiveClip("c.wav", "Clap", 1, oneShot = true)).withAt(9, LiveClip("s.wav", "Snap", 1, oneShot = true)))
        }
        val recorder = Recorder(400_000)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        until("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        val ctl = vm.padLive.challenge
        val ears = Ears()
        ctl.player = ears
        ctl.exampleForTest = { ch -> Pcm(FloatArray(PadChallenge.exampleFrames(ch, 48_000) * 2), 2, 48_000) }
        ctl.open(1)
        ctl.listen()
        idle()
        // A take ending on its bar still records: it must be over, not only told to end.
        val both = ears.played > 0 && vm.padLive.played.ui.value.let { it is PlayedTakeUi.Recording || it is PlayedTakeUi.Ending }
        ctl.close()
        vm.padLive.played.cancel()
        idle()
        assertFalse("the example plays and the take still records what comes out", both)
    }
}
