package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone live: red proofs on the Live grid (stop, cell recording, bricks holding a song passage). */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveGrilleTest {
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

    private fun recordingCell(): RhythmViewModel = twoScenes().also { vm ->
        vm.newScene()
        vm.selectScene(0)
        vm.playedClockForTest = 3.0
        vm.recordCell(SongPart.DRUMS, 2)
        assertEquals(CellRecording(SongPart.DRUMS, 2), vm.cellRecording.value)
        vm.playedClockForTest = 16.1
        vm.liveDrumHit(2)
    }

    /** ■ pressed during a cell recording, then Back: the music does not start again by itself. */
    @Test
    fun leavingAfterStopDoesNotStartTheMusic() {
        val vm = recordingCell()
        vm.playedClockForTest = 32.0
        if (vm.transport.value.playing) vm.togglePlay()
        assertFalse(vm.transport.value.playing)
        vm.leaveLive()
        assertFalse("the music starts again on leaving", vm.transport.value.playing)
    }

    /** ■ pressed during a cell recording: what was played is kept, not a banner left waiting. */
    @Test
    fun stopEndsTheCellRecording() {
        val vm = recordingCell()
        vm.playedClockForTest = 32.0
        if (vm.transport.value.playing) vm.togglePlay()
        assertNull("still said recording, the music stopped", vm.cellRecording.value)
        assertTrue(vm.project.value.cellHasContent(SongPart.DRUMS, 2))
    }

    /** A brick holding a passage of the song is not taken by « Dupliquer ». */
    @Test
    fun duplicatingDoesNotTakeABrickWithASongPassage() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(remix = it.remix.copy(setId = "s", name = "M").withCell(1, RemixCell(1, "b.wav", "Passage"))) }
        vm.duplicateScene()
        val p = vm.project.value
        assertNull("the copy (brick ${p.scene}) also plays a passage nobody put there", p.remix.cell(p.scene))
    }
}
