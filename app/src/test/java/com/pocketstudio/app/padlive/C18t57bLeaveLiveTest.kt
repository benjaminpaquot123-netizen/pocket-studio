package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-57B, C18-live-119 (from CHERCHE-18): Pad Live left while « Enregistrer ce que je joue » records. */
@RunWith(RobolectricTestRunner::class)
class C18t57bLeaveLiveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) 300_000L else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(600_000) { 0.1f }
    }

    @Before
    fun setUp() { File(app.filesDir, "projects").deleteRecursively() }

    @After
    fun end() { NativeEngine.sink = null }

    private fun idle(ms: Long = 200) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun vmWithPads() = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            p.copy(padLive = PadLiveSet(home = true), live = PadLive.newProject().live
                .withAt(8, LiveClip("c.wav", "Clap", 1, oneShot = true)).withAt(9, LiveClip("s.wav", "Snap", 1, oneShot = true)))
        }
    }

    /** ← (what closes Pad Live calls): the take does not go on listening to the other pages. */
    @Test
    fun leavingPadLiveEndsTheTakeOfWhatIsPlayed() {
        val vm = vmWithPads()
        val recorder = Recorder()
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        val end = System.currentTimeMillis() + 10_000
        while (vm.padLive.played.ui.value !is PlayedTakeUi.Recording) { check(System.currentTimeMillis() < end); idle(20); Thread.sleep(5) }
        vm.leaveLiveEndingTake()
        idle(1_000)
        val on = vm.padLive.played.ui.value is PlayedTakeUi.Recording
        assertFalse("Pad Live is closed and the take still records", on)
        // Kept, not thrown away: it ends as a take pressed « stop » does.
        val kept = System.currentTimeMillis() + 30_000
        while (vm.padLive.played.ui.value !is PlayedTakeUi.Done) {
            check(System.currentTimeMillis() < kept) { "the take is not kept: ${vm.padLive.played.ui.value}" }
            idle(20); Thread.sleep(5)
        }
    }

    /** Nothing being recorded: leaving says nothing and starts nothing. */
    @Test
    fun leavingWithoutATakeSaysNothing() {
        val vm = vmWithPads()
        vm.padLive.played.sourceForTest = Recorder()
        val before = vm.padLive.played.ui.value
        vm.leaveLiveEndingTake()
        idle(1_000)
        assertEquals(before, vm.padLive.played.ui.value)
    }
}
