package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41: « ■ Tout » during a Live take (V1-112), and a take that waits for a launch (V1-096). */
@RunWith(RobolectricTestRunner::class)
class C18t41LiveTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    /** Two bricks, A plays, ● pressed on step 5. */
    private fun ready(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        assertTrue("armed: ${vm.take.value}", vm.take.value is TakeUi.Armed)
    }

    private fun at(vm: RhythmViewModel, step: Int) { vm.takeClockForTest = step; vm.tickPerformance() }

    private fun landed(vm: RhythmViewModel, scene: Int, step: Int) { for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, scene, step) }

    /** « ■ Tout » during the take: the music stops on the line, the take goes on, a brick launched next is in it. */
    @Test
    fun stopAllDuringATakeCutsTheMusicAndTheTakeGoesOn() {
        val vm = ready()
        vm.launchRow(0)
        landed(vm, 0, 16)
        at(vm, 16)
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.stopLiveAll()
        landed(vm, -1, 32)
        at(vm, 36)
        assertTrue("every track is stopped", vm.liveGrid.value!!.slots.all { it.playing < 0 })
        assertTrue("the take goes on: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        assertTrue("its clock too", vm.transport.value.playing)
        vm.launchRow(1)
        landed(vm, 1, 48)
        at(vm, 52)
        vm.togglePerformance()
        assertEquals("a bar of A, a bar of silence, a bar of B: ${vm.project.value.song}", 3, vm.project.value.song.size)
        assertEquals("the silence is written", setOf(SongPart.DRUMS, SongPart.ACID), vm.project.value.song[1].muted.intersect(setOf(SongPart.DRUMS, SongPart.ACID)))
    }

    /** Once the take is over, « ■ Tout » stops the transport again. */
    @Test
    fun controlStopAllAfterTheTakeStopsTheTransport() {
        val vm = ready()
        vm.togglePerformance()
        vm.stopLiveAll()
        landed(vm, -1, 16)
        assertFalse(vm.transport.value.playing)
    }

    /** « Prêt : l'enregistrement part au prochain lancement »: the bars go by, nothing is recorded. */
    @Test
    fun aTakeReadyWaitsForALaunch() {
        val vm = ready()
        for (s in listOf(16, 20, 32, 40)) at(vm, s)
        assertTrue("no brick launched, the take left alone: ${vm.take.value}", vm.take.value is TakeUi.Armed)
    }

    /** A brick launched: the take starts on its line. */
    @Test
    fun aTakeReadyStartsWithTheBrickLaunched() {
        val vm = ready()
        for (s in listOf(16, 32, 40)) at(vm, s)
        vm.launchPad(SongPart.DRUMS, 1)
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 48)
        at(vm, 48)
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        at(vm, 60)
        vm.togglePerformance()
        assertEquals("one bar, as launched", listOf(1), vm.project.value.song.map { it.bars ?: 1 })
    }
}
