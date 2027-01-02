package com.pocketstudio.app

import com.pocketstudio.app.live.*
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveSlots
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

/** C18T-13: a cell recording and ■, a microphone take heard wherever it is put, a record refused aloud (C18-live-15, -92, -96). */
@RunWith(RobolectricTestRunner::class)
class C18t13LiveGrilleTest {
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
        assertFalse("the music started with nothing to record", vm.transport.value.playing)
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
            if (vm.transport.value.playing) vm.togglePlay()  // nothing left waiting for its launch line
        } finally {
            com.pocketstudio.engine.NativeEngine.sink = null
        }
    }
}
