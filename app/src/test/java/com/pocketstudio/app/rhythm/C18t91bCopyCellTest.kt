package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.LiveSlots
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot C18T-91B: the reason given when something is refused or lost. */
@RunWith(RobolectricTestRunner::class)
class C18t91bCopyCellTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (type == 39) staged += value }
        /** What was staged for a later swap (CMD_STAGING), in order. */
        val staged = java.util.concurrent.CopyOnWriteArrayList<Float>()
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null
    private val sink = Silent()

    @After
    fun noEngine() {
        vmUnderTest?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    /** A song of two parts, two sounds on the live pads, the music playing. */
    private fun live(prepare: (RhythmViewModel) -> Unit = {}): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        vmUnderTest = vm
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        prepare(vm)
        shadowOf(Looper.getMainLooper()).idle()
        vm.togglePlay()
        return vm
    }

    private fun full(p: Project, tracks: Int): Project {
        var q = p
        repeat(tracks - q.audioTracks.size) { q = q.addAudioTrack()!! }
        return q.copy(audioTracks = q.audioTracks.map { it.copy(clip = AudioClip("x${it.id}.wav", "Voix", 2.0, scene = 0)) })
    }

    private fun copyVoice(tracks: Int): Pair<Boolean, String?> {
        val vm = live { v -> v.session.edit { full(it, tracks) } }
        assertEquals(tracks, vm.project.value.audioTracks.size)
        val before = vm.project.value
        val key = SongPart.audio(before.audioTracks[0].id)
        val said = vm.copyCell(key, 0, key, 1)
        if (!said) assertEquals("nothing written", before, vm.project.value)
        return said to vm.notice.value
    }

    /** « Copier une autre case » from the very same audio track, no track free: the reason is the room, not the kind. */
    @Test
    fun copyingACellOfTheSameTrackDoesNotAskForTheSameTrack() {
        val (done, notice) = copyVoice(8)
        assertFalse(done)
        assertFalse("it IS the same track: « $notice »", notice.orEmpty().contains("même piste"))
        assertTrue("the room: « $notice »", notice.orEmpty().contains("huit pistes audio"))
    }

    @Test
    fun control_withATrackFreeTheSameCopyWorks() = assertTrue(copyVoice(7).first)

    /** A cell waits, another part is chosen, the cell changes before the bar: what the part staged stays as it is. */
    @Test
    fun aWaitingCellChangedAfterAnotherPartWasChosenLeavesThatPartAlone() {
        val vm = live()
        vm.launchPad(SongPart.DRUMS, 1)
        assertEquals("the cell waits", 1, vm.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending)
        vm.stageScene(1, 0)
        vm.sessionPendingForTest(1)
        assertTrue("the part waits", vm.somethingWaits())
        assertEquals("the cell still waits", 1, vm.liveGrid.value?.slot(LiveSlots.DRUMS)?.pending)
        sink.staged.clear()
        vm.restageCell(SongPart.DRUMS, 1)
        assertEquals("the cell went over the part that waits", emptyList<Float>(), sink.staged.toList())
    }

    private fun RhythmViewModel.sessionPendingForTest(scene: Int) { _sessionUi.value = _sessionUi.value.copy(pending = scene) }

    @Test
    fun control_aWaitingCellAloneIsSentAgain() {
        val vm = live()
        vm.launchPad(SongPart.DRUMS, 1)
        sink.staged.clear()
        vm.restageCell(SongPart.DRUMS, 1)
        assertEquals(listOf(1f, 0f), sink.staged.toList())
    }
}
