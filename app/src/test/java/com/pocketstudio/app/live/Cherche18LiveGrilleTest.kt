package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import kotlinx.coroutines.flow.MutableStateFlow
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

    /**
     * ■, then the cell touched to end it: what was played is written. The music stopped, the clock read
     * is the wall's since the app opened (playedClock), far past the transport's: here five minutes.
     */
    @Test
    fun aCellEndedAfterStopKeepsWhatWasPlayed() {
        val vm = recordingCell()
        vm.playedClockForTest = 32.0
        if (vm.transport.value.playing) vm.togglePlay()
        vm.playedClockForTest = 2400.0
        vm.stopCellRecording()
        assertTrue("the cell is empty, said: « ${vm.notice.value} »", vm.project.value.cellHasContent(SongPart.DRUMS, 2))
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

    /** « Vider la case » of brick B: the sound keeps playing in the other bricks. */
    @Test
    fun emptyingOneAudioCellKeepsTheOthers() {
        val vm = twoScenes()
        vm.addAudioTrack()
        val id = vm.project.value.audioTracks.last().id
        val key = SongPart.audio(id)
        vm.session.edit { p -> p.copy(audioTracks = p.audioTracks.map { if (it.id == id) it.copy(clip = AudioClip("v.wav", "Voix", seconds = 2.0)) else it }) }
        assertTrue(vm.project.value.cellHasContent(key, 0) && vm.project.value.cellHasContent(key, 1))
        vm.clearCell(key, 1)
        assertFalse("the cell emptied", vm.project.value.cellHasContent(key, 1))
        assertTrue("the cell of brick A was not touched", vm.project.value.cellHasContent(key, 0))
    }

    /** « Jouer et enregistrer ici » on an audio cell while a sound is being cut: said, and the music does not start alone. */
    @Test
    fun recordingAnAudioCellWhileASoundIsPreparedIsSaid() {
        val vm = twoScenes()
        vm.addAudioTrack()
        val f = RhythmViewModel::class.java.getDeclaredField("_sampleTask").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (f.get(vm) as MutableStateFlow<SampleTask>).value = SampleTask.Busy("Découpe de la voix en phrases…")
        val before = vm.notice.value
        vm.recordCell(SongPart.audio(vm.project.value.audioTracks.last().id), 1)
        assertNull(vm.cellRecording.value)
        assertTrue("nothing records and nothing is said (music playing: ${vm.transport.value.playing})", vm.notice.value != null && vm.notice.value != before)
    }

    /** A microphone take recorded in an audio cell whose track already has a clip in another brick: it is launched, as said. */
    @Test
    fun aMicTakePlacedOnAnotherTrackIsHeard() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        try {
            val vm = twoScenes()
            vm.addAudioTrack()
            val id = vm.project.value.audioTracks.last().id
            val key = SongPart.audio(id)
            vm.session.edit { p -> p.copy(audioTracks = p.audioTracks.map { if (it.id == id) it.copy(clip = AudioClip("v.wav", "Voix", seconds = 2.0, scene = 0)) else it }) }
            assertFalse(vm.project.value.cellHasContent(key, 1))
            val rate = 48_000
            val perStep = rate * 15.0 / vm.project.value.tempoBpm
            vm.cellMicForTest = Pcm(FloatArray((38 * perStep).toInt()) { i -> if (i >= (4 * perStep).toInt()) 0.3f * kotlin.math.sin(i * 0.05f) else 0f }, 1, rate) to 12.0
            vm.launchRow(0)  // brick A plays, brick B's cell records
            vm.recordCell(key, 1)
            vm.stopCellRecording()
            fun taken() = vm.project.value.audioTracks.firstOrNull { it.clip?.scene == 1 }
            val end = System.currentTimeMillis() + 10_000
            while ((taken() == null || vm.sampleTask.value is SampleTask.Busy) && System.currentTimeMillis() < end) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(20)
            }
            val slot = LiveSlots.of(SongPart.audio(taken()!!.id))!!
            val state = vm.liveGrid.value!!
            assertEquals("the column holding the take plays or waits for brick B: ${state.slots}", 1, state.slots[slot].let { it.pending ?: it.playing })
        } finally {
            com.pocketstudio.engine.NativeEngine.sink = null
        }
    }

    /** « Solo » put on another track in Mix: the columns it silences are shown muted on Live, as those Mix mutes. */
    @Test
    fun aColumnSilencedByASoloInMixIsShownMuted() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.toggleSolo(1) // the 303's strip
        assertTrue("columns shown cut: ${vm.liveCutElsewhere()}", com.pocketstudio.model.SongPart.DRUMS in vm.liveCutElsewhere())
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
