package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLive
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
 * BenStudio Test v36, LP-39 (and LP-05, LP-09, LP-53 after it: « pas de son 3 s après le départ »), replayed without
 * the bench: in a fresh « Live » project, Pad Live's ● starts the music (the take with the scene shown), and after
 * the take and its undo, ● starts it again.
 */
@RunWith(RobolectricTestRunner::class)
class V36PadLiveRecSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Ends what the test started (the take's clock, the transport), as the screen's ■ would. */
    private fun stopAll(vm: RhythmViewModel) {
        if (vm.take.value.running) vm.togglePerformance()
        if (vm.take.value.running) vm.togglePerformance()
        if (vm.transport.value.playing) vm.togglePlay()
        idle(300)
    }

    private fun liveVm() = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p -> PadLive.newProject().let { n -> p.copy(name = n.name, tempoBpm = n.tempoBpm, live = n.live, padLive = n.padLive) } }
    }

    @Test
    fun recStartsTheMusic() {
        val vm = liveVm()
        try {
            vm.padLive.record(vm::togglePerformance)
            assertTrue("● starts the music", vm.transport.value.playing)
        } finally {
            stopAll(vm)
        }
    }

    @Test
    fun afterATakeAndItsUndoRecStartsTheMusicAgain() {
        val vm = liveVm()
        try {
            vm.takeClockForTest = 0
            vm.padLive.record(vm::togglePerformance)
            vm.takeClockForTest = 16
            vm.tickPerformance()
            assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
            vm.takeClockForTest = 40
            vm.padLive.record(vm::togglePerformance)  // « Fin »
            idle(500)
            vm.undo()
            idle(500)
            assertFalse("after the undo nothing runs: ${vm.take.value}", vm.take.value.running)
            vm.takeClockForTest = -1
            vm.padLive.record(vm::togglePerformance)
            assertTrue("● after the take and its undo starts the music again", vm.transport.value.playing)
        } finally {
            stopAll(vm)
        }
    }
}
