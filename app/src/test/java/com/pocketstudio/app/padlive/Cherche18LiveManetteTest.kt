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
import com.pocketstudio.model.SongPart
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

    /** Pads alone, the transport stopped: the screen shows ■ and stops them; the controller's ■ too. */
    @Test
    fun theControllersStopStopsPadsPlayingAlone() {
        val v = padLiveShown()
        v.livePadsSoundingForTest = setOf(PadLive.pad(0, 0))
        val said = rhythmKnobHost(v).act(ControllerAction.Stop)
        assertTrue("■ answers nothing while a loop plays: $said", said != null)
    }

    /** A take already in the song: the next one goes after it, by the controller's ● as by the screen's. */
    @Test
    fun theControllersRecordKeepsTheFirstPerf() {
        val v = padLiveShown()
        v.session.edit { it.copy(song = List(4) { SongPart() }, liveTake = "take-1") }
        v.takeClockForTest = 0
        rhythmKnobHost(v).act(ControllerAction.Record)
        assertTrue("armed: ${v.take.value}", v.take.value is TakeUi.Armed || v.take.value is TakeUi.Recording)
        assertTrue("the second perf replaces the first", v.takeAppend.value)
    }

    /** « Fin » by the controller's ●: the set is over, everything stops as with the screen's. */
    @Test
    fun theControllersEndStopsEverything() {
        val v = padLiveShown()
        v.takeClockForTest = 0
        v.padLive.record { v.togglePerformance() }
        v.tickPerformance()
        assertTrue("recording: ${v.take.value}", v.take.value is TakeUi.Recording)
        v.takeClockForTest = 32
        rhythmKnobHost(v).act(ControllerAction.Record)
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("ended: ${v.take.value}", v.take.value is TakeUi.Done)
        assertFalse("the music goes on after the end", v.transport.value.playing)
    }
}
