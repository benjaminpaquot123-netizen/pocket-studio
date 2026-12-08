package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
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
 * Lot F44, LP-09: « Quand je touche « Fin » de l'enregistrement du set, la lecture s'arrête aussi. »
 * Pad Live's ● ends the take on « Fin »; the transport kept playing after it, so the set went on alone.
 */
@RunWith(RobolectricTestRunner::class)
class F44FinStopsPlayTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun liveVm() = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p -> PadLive.newProject().let { n -> p.copy(name = n.name, tempoBpm = n.tempoBpm, live = n.live, padLive = n.padLive) } }
        idle(200)
    }

    @Test
    fun finStopsThePlayback() {
        val vm = liveVm()
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.padLive.record(vm::togglePerformance)  // ● armed for the next bar line
        assertTrue("armed: ${vm.take.value}", vm.take.value is TakeUi.Armed)
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.takeClockForTest = 40
        vm.padLive.record(vm::togglePerformance)  // « Fin »
        assertFalse("the take is over: ${vm.take.value}", vm.take.value.running)
        assertFalse("« Fin » stops the playback too", vm.transport.value.playing)
    }

    @Test
    fun theFirstTouchStillStartsTheTake() {
        val vm = liveVm()
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.padLive.record(vm::togglePerformance)
        assertTrue("● while playing: armed", vm.take.value is TakeUi.Armed)
        assertTrue("● while playing: armed, the playback goes on", vm.transport.value.playing)
        // Review: cancelling the armed take from Pad Live's ● is not « Fin »: the playback goes on.
        vm.padLive.record(vm::togglePerformance)
        assertFalse("cancelled", vm.take.value.running)
        assertTrue("a cancel keeps the playback", vm.transport.value.playing)
        vm.togglePlay()
        idle(200)
    }
}
