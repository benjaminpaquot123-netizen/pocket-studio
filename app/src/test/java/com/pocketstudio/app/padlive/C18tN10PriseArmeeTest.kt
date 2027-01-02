package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadChallenge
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

/** Lot C18T-N10, point 8: « Une prise armée que l'appli désarme me le dit. » (bench of [C18t50ExampleTakeTest]) */
@RunWith(RobolectricTestRunner::class)
class C18tN10PriseArmeeTest {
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

    /** « Enregistrer ce que je joue » touched, its first bar not come yet. */
    private fun armed(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            p.copy(padLive = PadLiveSet(home = true), live = PadLive.newProject().live
                .withAt(8, LiveClip("c.wav", "Clap", 1, oneShot = true)).withAt(9, LiveClip("s.wav", "Snap", 1, oneShot = true)))
        }
        vm.padLive.played.sourceForTest = Recorder(400_000)
        vm.padLive.played.press()
        idle()
        assertEquals("control: armed", PlayedTakeUi.Armed, vm.padLive.played.ui.value)
        return vm
    }

    private fun assertSaid(vm: RhythmViewModel) {
        assertEquals("control: no longer armed", PlayedTakeUi.Ready, vm.padLive.played.ui.value)
        val said = vm.padLive.played.message.value.orEmpty()
        assertTrue("not a word of the take: « $said »", "Enregistrer ce que je joue" in said && "annulée" in said)
    }

    /** « Écouter » of a challenge. */
    @Test
    fun aChallengeHeardSaysTheArmedTakeIsOff() {
        val vm = armed()
        val ctl = vm.padLive.challenge
        ctl.player = Ears()
        ctl.exampleForTest = { ch -> Pcm(FloatArray(PadChallenge.exampleFrames(ch, 48_000) * 2), 2, 48_000) }
        ctl.open(1)
        ctl.listen()
        idle()
        assertSaid(vm)
        ctl.close()
        idle()
    }

    /** « Tout couper ». */
    @Test
    fun everythingCutSaysTheArmedTakeIsOff() {
        val vm = armed()
        vm.padLive.played.endForCut()
        idle()
        assertSaid(vm)
    }

    /** Control: its own button touched again, I know it. */
    @Test
    fun control_myOwnTouchSaysNothing() {
        val vm = armed()
        vm.padLive.played.press()
        idle()
        assertEquals(PlayedTakeUi.Ready, vm.padLive.played.ui.value)
        assertTrue("annulée" !in vm.padLive.played.message.value.orEmpty())
    }
}
