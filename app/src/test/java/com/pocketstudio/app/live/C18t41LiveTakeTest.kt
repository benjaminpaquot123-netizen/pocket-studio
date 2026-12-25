package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveFxSettings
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

/** C18T-41: « ■ Tout » during a Live take (V1-112). */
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

    /** A live pad looping and a « Montée » sound on their own: « ■ Tout » during the take cuts them too, on the same line. */
    @Test
    fun stopAllDuringATakeCutsThePadsAndTheEffectsToo() {
        val vm = ready()
        vm.liveCommandsForTest = mutableListOf()
        var padsCut = 0
        vm.liveStoppedForTest = { padsCut++ }
        vm.launchRow(0)
        landed(vm, 0, 16)
        at(vm, 16)
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.liveRiser()
        vm.stopLiveAll()
        assertEquals("nothing before the line", 0, padsCut)
        vm.liveCommandsForTest!!.clear()
        landed(vm, -1, 32)
        at(vm, 36)
        assertEquals("the pads are cut", 1, padsCut)
        assertTrue("the Montée goes on: ${vm.liveCommandsForTest}", vm.liveCommandsForTest!!.any { it.startsWith("perf ${LiveFxSettings.ENGINE_RESET_ALL} ") })
        assertTrue("the take goes on: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        vm.stop()  // no take left to the next test
    }
}
