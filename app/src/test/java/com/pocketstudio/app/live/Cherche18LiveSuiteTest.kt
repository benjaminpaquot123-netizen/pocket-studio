package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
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

/** CHERCHE-18, zone live, fourth pass: a brick moved while it plays, the real microphone path of the audio cells. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveSuiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun unplug() {
        opened?.let { vm -> vm.cancelCellRecording(); vm.stop() }
        settle { opened?.sampleTask?.value !is SampleTask.Busy }
        BenchMic.unplug()
        NativeEngine.sink = null
    }

    private var opened: RhythmViewModel? = null

    private fun threeBricks(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        opened = vm
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.duplicateScene()
    }

    /** Brick C plays and is moved to F: Live lights it at its new place. */
    @Test
    fun aBrickMovedWhilePlayingStaysLitAtItsNewPlace() {
        val vm = threeBricks()
        vm.selectScene(2)
        vm.togglePlay()
        assertEquals(2, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).playing)
        vm.moveScene(2, 5)
        assertEquals("the brick moved is the one shown", 5, vm.project.value.scene)
        assertEquals("the cell lit on Live", 5, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).playing)
    }

    /** Brick B waits for the line and is moved to G: it waits at its new place, and the screens follow it there. */
    @Test
    fun aBrickMovedWhileWaitingWaitsAtItsNewPlace() {
        val vm = threeBricks()
        vm.selectScene(0)
        vm.togglePlay()
        vm.launchRow(1)
        assertEquals(1, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).pending)
        vm.moveScene(1, 6)
        assertEquals("the cell waiting on Live", 6, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).pending)
    }

    /** Time goes by, on the phone's clock (the microphone's) and on the transport's. */
    private fun sing(vm: RhythmViewModel, seconds: Int) {
        repeat(seconds * 2) {
            vm.playedClockForTest = vm.playedClockForTest!! + vm.project.value.tempoBpm / 15.0 / 2
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
            Thread.sleep(8)
        }
    }

    private fun settle(done: () -> Boolean) {
        val end = System.currentTimeMillis() + 6_000
        while (!done() && System.currentTimeMillis() < end) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
    }

    private fun micStarted(count: Int) {
        settle { BenchMic.opened >= count }
        assertEquals("microphones opened", count, BenchMic.opened)
    }

    private fun audioReady(): Pair<RhythmViewModel, String> {
        BenchMic.plugIn()
        NativeEngine.sink = BenchEngine()
        val vm = threeBricks()
        vm.addAudioTrack()
        vm.newScene()
        vm.newScene()
        vm.selectScene(0)
        vm.playedClockForTest = 0.0
        vm.launchRow(0)
        return vm to SongPart.audio(vm.project.value.audioTracks.first().id)
    }

    /** The witness: one cell sung, then touched, gets its take. */
    @Test
    fun oneAudioCellSungAndTouchedIsFilled() {
        val (vm, key) = audioReady()
        vm.recordCell(key, 1)
        micStarted(1)
        sing(vm, 6)
        vm.stopCellRecording()
        settle { vm.project.value.cellHasContent(key, 1) }
        assertTrue("said: ${vm.notice.value}", vm.project.value.cellHasContent(key, 1))
    }

    /** A second audio cell started while the first records: touched again, its microphone closes. */
    @Test
    fun theSecondAudioCellRecordedInARowCanBeEnded() {
        val (vm, key) = audioReady()
        vm.recordCell(key, 1)
        micStarted(1)
        sing(vm, 6)
        vm.recordCell(key, 2)
        assertEquals("the second cell records", CellRecording(key, 2), vm.cellRecording.value)
        micStarted(2)
        sing(vm, 6)
        vm.stopCellRecording()
        settle { false } // the first take placed, the second closed: six real seconds
        assertTrue("the first cell has its take", vm.project.value.cellHasContent(key, 1))
        val closed = BenchMic.delivered
        sing(vm, 3)
        assertEquals("the microphone still listens after « Fin »", closed, BenchMic.delivered)
    }

    /** No maximum length (DECISIONS, 2026-10-30): 45 s sung without touching the cell, it still records. */
    @Test
    fun aLongMicTakeIsNotPlacedBeforeTheCellIsTouched() {
        val (vm, key) = audioReady()
        vm.recordCell(key, 1)
        micStarted(1)
        sing(vm, 60)
        settle { vm.project.value.cellHasContent(key, 1) }
        assertEquals("the page still says it records", CellRecording(key, 1), vm.cellRecording.value)
        assertFalse("tempo ${vm.project.value.tempoBpm}: the take was placed and loops by itself", vm.project.value.cellHasContent(key, 1))
    }
}
