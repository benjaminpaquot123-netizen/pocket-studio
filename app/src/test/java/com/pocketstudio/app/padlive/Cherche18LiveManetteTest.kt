package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.midi.ControllerAction
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.partSteps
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

/** CHERCHE-18, zone live: a controller's ▶ ■ ● while Pad Live is shown do what Pad Live's own do. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveManetteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var vm: RhythmViewModel? = null

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun tearDown() {
        vm?.run {
            takeClockForTest = -1
            if (performanceTaking) togglePerformance()
            livePadsSoundingForTest = emptySet()
            stop()
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** The home « Live » project, a loop on its first row, Pad Live on the screen. */
    private fun padLiveShown(): RhythmViewModel = RhythmViewModel(app).also {
        vm = it
        it.livePadsSoundingForTest = emptySet()
        it.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = n.tempoBpm, padLive = PadLiveSet(home = true, page = 0), live = n.live.with(PadLive.pad(0, 0), LiveClip("c.wav", "Boucle", 4)))
        }
        it.padLive.shown = true
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun rowsLaunchedBy(play: (RhythmViewModel) -> Unit): List<Int> {
        val v = padLiveShown()
        val rows = mutableListOf<Int>()
        v.padLive.rowForTest = { first, _, _ -> rows += first }
        play(v)
        shadowOf(Looper.getMainLooper()).idle()
        return rows
    }

    /** The reference: the screen's own ▶. */
    @Test
    fun theScreensPlayLaunchesTheFirstLoop() = assertEquals(listOf(PadLive.pad(0, 0)), rowsLaunchedBy { it.padLive.play() })

    @Test
    fun theControllersPlayLaunchesTheFirstLoopToo() =
        assertEquals("nothing is heard", listOf(PadLive.pad(0, 0)), rowsLaunchedBy { rhythmKnobHost(it).act(ControllerAction.TogglePlay(live = true)) })

    /** Pads alone, the transport stopped: the screen shows ■ and cuts them; the controller's ■ too. */
    @Test
    fun theControllersStopStopsPadsPlayingAlone() {
        val v = padLiveShown()
        v.livePadsSoundingForTest = setOf(PadLive.pad(0, 0))
        var cut = false
        v.liveStoppedForTest = { cut = true }
        rhythmKnobHost(v).act(ControllerAction.Stop)
        assertTrue("■ leaves the loop playing", cut)
    }

    /** A perf of [steps] steps from ● to « Fin », by the screen's button or the controller's; true when it cut the pads. */
    private fun perf(v: RhythmViewModel, steps: Int, controller: Boolean): Boolean {
        var cut = false
        fun press() {
            if (controller) rhythmKnobHost(v).act(ControllerAction.Record) else v.padLive.record { v.togglePerformance() }
        }
        v.takeClockForTest = 0
        press()
        v.tickPerformance()
        assertTrue("recording: ${v.take.value}", v.take.value is TakeUi.Recording)
        v.takeClockForTest = steps
        v.liveStoppedForTest = { cut = true }
        press()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("ended: ${v.take.value}", v.take.value is TakeUi.Done)
        return cut
    }

    private fun stepsAfterTwoPerfs(controller: Boolean): Int {
        val v = padLiveShown()
        perf(v, 64, controller = false)
        assertEquals("the first perf", 64, v.project.value.run { song.sumOf { partSteps(it) } })
        perf(v, 32, controller)
        return v.project.value.run { song.sumOf { partSteps(it) } }
    }

    /** The reference: the screen's ● writes the second perf after the first. */
    @Test
    fun theScreensRecordKeepsTheFirstPerf() = assertEquals(96, stepsAfterTwoPerfs(controller = false))

    @Test
    fun theControllersRecordKeepsTheFirstPerf() = assertEquals("steps of the song", 96, stepsAfterTwoPerfs(controller = true))

    /** The reference: « Fin » on the screen cuts the playback and the pads. */
    @Test
    fun theScreensEndStopsEverything() {
        val v = padLiveShown()
        assertTrue("the pads", perf(v, 32, controller = false))
        assertFalse("the playback", v.transport.value.playing)
    }

    @Test
    fun theControllersEndStopsEverything() {
        val v = padLiveShown()
        val cut = perf(v, 32, controller = true)
        assertTrue("pads cut: $cut, playback going on: ${v.transport.value.playing}", cut && !v.transport.value.playing)
    }
}
