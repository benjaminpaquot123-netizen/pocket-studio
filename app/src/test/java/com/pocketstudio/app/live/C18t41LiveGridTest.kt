package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41: « ■ Tout » stays armed whatever is touched before its line (C18-live-17, C18-live-18). */
@RunWith(RobolectricTestRunner::class)
class C18t41LiveGridTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun twoScenes(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
    }

    /** The reference: « ■ Tout » alone stops the transport. */
    @Test
    fun stopAllAloneStopsTheTransport() {
        val vm = twoScenes()
        vm.launchRow(0)
        vm.stopLiveAll()
        for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, -1, 16)
        assertFalse(vm.transport.value.playing)
    }

    /** « ■ Tout », then the ■ of a column before the line: everything still stops, the transport too. */
    @Test
    fun aColumnStopAfterStopAllStillStopsEverything() {
        val vm = twoScenes()
        vm.launchRow(0)
        vm.stopLiveAll()
        vm.stopLiveTrack(SongPart.DRUMS)
        for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, -1, 16)
        assertFalse("nothing plays, the transport runs on in silence", vm.transport.value.playing)
    }

    /** « ■ Tout », then the page scrolled with a finger put on a cell: the finger's launch alone is taken back, everything still stops. */
    @Test
    fun scrollingAfterStopAllStillStopsEverything() {
        val vm = twoScenes()
        vm.launchRow(0)
        vm.stopLiveAll()
        assertTrue("the finger down", vm.pressLive(SongPart.DRUMS, 1))
        vm.retractLive(SongPart.DRUMS)
        for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, -1, 16)
        assertFalse("nothing plays, the transport runs on in silence", vm.transport.value.playing)
    }
}
