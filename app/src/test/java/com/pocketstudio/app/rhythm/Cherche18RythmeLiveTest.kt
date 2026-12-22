package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: takes played on the Live page and what they leave in the song. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeLiveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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

    private fun settle(vm: RhythmViewModel, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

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

    /** One take of four bars from step [from], with pad [pad] tapped in it (null: none). */
    private fun take(vm: RhythmViewModel, from: Int, pad: Int?) {
        sink.clock = from + 5
        vm.togglePerformance()
        sink.clock = from + 16
        sink.mark = from + 16
        vm.tickPerformance()
        assertTrue("the take runs: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.clock = from + 17
        if (pad != null) vm.toggleLive(pad)
        sink.clock = from + 80
        vm.togglePerformance()
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
    }

    private fun padsTrack(p: Project) = p.audioTracks.firstOrNull { it.name == "Pads live" }

    private fun written(vm: RhythmViewModel) {
        settle(vm) { padsTrack(vm.project.value) != null }
        assertNotNull("the pads are kept: ${vm.sampleTask.value}, ${vm.notice.value}", padsTrack(vm.project.value))
    }

    /** « Annuler » while the pads are still being written: they do not come back, and « Rétablir » brings the take back. */
    @Test
    fun aTakeUndoneWhileItsPadsAreWrittenStaysUndone() {
        val vm = live()
        take(vm, 0, pad = 0)
        assertNull("still being written", padsTrack(vm.project.value))
        vm.undo()
        pass(100)
        assertTrue("« Rétablir » offered", vm.session.canRedo.value)
        repeat(100) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(20) }
        assertNull("pads of a take undone", padsTrack(vm.project.value))
        assertTrue("« Rétablir » still offered", vm.session.canRedo.value)
    }

    /** A second take, without pads, in a new version of the song: the pads of the first are not heard in it. */
    @Test
    fun aNewTakeDoesNotPlayThePadsOfTheOneBefore() {
        val vm = live()
        take(vm, 0, pad = 0)
        written(vm)
        val id = padsTrack(vm.project.value)!!.id
        take(vm, 112, pad = null)
        pass(200)
        val p = vm.project.value
        assertEquals("the first take is kept as a version", 2, p.songVersions.size)
        val clip = p.audioTracks.firstOrNull { it.id == id }?.clip
        assertTrue("the old pads are heard in ${p.song.count { clip != null && p.audioPlays(id, it) }} parts of ${p.song.size}", clip == null || p.song.none { p.audioPlays(id, it) })
    }

    /** Eight audio tracks, all empty: the pads of the take go on one of them. */
    @Test
    fun thePadsOfATakeUseAnEmptyAudioTrack() {
        val vm = live { v -> repeat(8) { v.addAudioTrack() } }
        assertEquals(AudioTrack.MAX, vm.project.value.audioTracks.size)
        take(vm, 0, pad = 0)
        settle(vm) { vm.project.value.audioTracks.any { it.clip != null } || vm.notice.value != null }
        assertTrue("said: ${vm.notice.value}", vm.project.value.audioTracks.any { it.clip != null })
    }

    /** The take undone with the arrow, then a new hit: « Annuler » of the « Morceau écrit » line leaves this hit alone. */
    @Test
    fun theWrittenSongLineNeverUndoesALaterChange() {
        val vm = live()
        take(vm, 0, pad = null)
        assertTrue(vm.canUndoPerformance())
        vm.undo()
        vm.toggleHit(3, 8)
        val mine = vm.project.value.drums
        vm.undoPerformance()
        assertEquals("the hit I just put", mine, vm.project.value.drums)
    }

    /** A key held while its track goes from one part to the next: the note is where it was played. */
    @Test
    fun aNoteHeldAcrossAPartChangeIsWrittenWhereItWasPlayed() {
        val vm = live()
        val slot = LiveSlots.INST
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16; sink.mark = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        vm.liveLaunchedForTest(slot, 0, 16)
        sink.clock = 30
        vm.liveNoteOn(0, 64, 0.8f)
        vm.liveLaunchedForTest(slot, 1, 32)
        sink.clock = 33
        vm.liveNoteOff(0, 64)
        fun starts(scene: Int) = vm.project.value.sceneView(scene).track(0).notes.notes.filter { it.pitch == 64 }.map { it.start / 24 }
        assertEquals("part played, then the next one", listOf(14) to emptyList<Int>(), starts(0) to starts(1))
    }

    /** The same key let go before the change. */
    @Test
    fun control_aNoteLetGoBeforeThePartChangeIsWrittenWhereItWasPlayed() {
        val vm = live()
        val slot = LiveSlots.INST
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16; sink.mark = 16
        vm.tickPerformance()
        vm.liveLaunchedForTest(slot, 0, 16)
        sink.clock = 30
        vm.liveNoteOn(0, 64, 0.8f)
        sink.clock = 31
        vm.liveNoteOff(0, 64)
        assertEquals(listOf(14), vm.project.value.sceneView(0).track(0).notes.notes.filter { it.pitch == 64 }.map { it.start / 24 })
    }

    /** The drums of B play while A is shown: once the pads take ends, the part that got the hits is shown. */
    @Test
    fun aPadsTakeWrittenInAnotherPartShowsIt() {
        val vm = live()
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 0)
        assertEquals(0, vm.project.value.scene)
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 10.0
        vm.hitPad(5)
        vm.recordTake(TakeSource.PADS)
        assertTrue("the hit went to the part heard", 10 in vm.project.value.sceneView(1).drums.lanes[5].hits)
        repeat(20) { pass(150) }
        assertEquals("said: ${vm.noteTake.value}", 1, vm.project.value.scene)
    }
}
