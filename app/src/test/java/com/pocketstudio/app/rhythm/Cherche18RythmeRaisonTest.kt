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

/** CHERCHE-18, zone « rythme »: the reason given when something is refused or lost. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeRaisonTest {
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
    private fun take(vm: RhythmViewModel, from: Int, pad: Int?, send: Boolean = false) {
        sink.clock = from + 5
        vm.togglePerformance()
        sink.clock = from + 16
        sink.mark = from + 16
        vm.tickPerformance()
        assertTrue("the take runs: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.clock = from + 17
        if (pad != null) vm.toggleLive(pad)
        if (send) vm.setSend(0, 0, 0.6f)
        sink.clock = from + 80
        vm.togglePerformance()
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
    }

    private fun full(p: Project, tracks: Int): Project {
        var q = p
        repeat(tracks - q.audioTracks.size) { q = q.addAudioTrack()!! }
        return q.copy(audioTracks = q.audioTracks.map { it.copy(clip = AudioClip("x${it.id}.wav", "Voix", 2.0, scene = 0)) })
    }

    private fun allCurves(p: Project): Project = p.copy(
        automation = List(16) { ch -> AutomationLane(AutoTarget(AutoTarget.PAN, ch), List(AutomationLane.STEPS) { 0.5f }) },
    )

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

    /** The pads and a setting of one take both lost: both are said. */
    @Test
    fun aTakeThatLosesItsPadsAndASettingSaysBoth() {
        val vm = live { v -> v.session.edit { allCurves(full(it, 8)) } }
        assertEquals(16, vm.project.value.automation.size)
        take(vm, 0, pad = 0, send = true)
        val said = vm.notice.value.orEmpty()
        assertTrue("the setting: « $said »", said.contains("Plus de place pour d'autres réglages"))
        assertTrue("the pads: « $said »", said.contains("pads live de cette prise"))
    }

    @Test
    fun control_aTakeThatLosesOnlyItsPadsSaysIt() {
        val vm = live { v -> v.session.edit { full(it, 8) } }
        take(vm, 0, pad = 0)
        assertTrue("« ${vm.notice.value} »", vm.notice.value.orEmpty().contains("pads live de cette prise"))
    }

    /** A setting of the take lost, its pads kept: the loss is still on screen once the pads are written. */
    @Test
    fun theLossOfASettingIsNotReplacedByThePadsBeingKept() {
        val vm = live { v -> v.session.edit(transform = ::allCurves) }
        take(vm, 0, pad = 0, send = true)
        assertTrue("said first: « ${vm.notice.value} »", vm.notice.value.orEmpty().contains("Plus de place"))
        settle(vm) { vm.project.value.audioTracks.any { it.name == "Pads live" } && vm.sampleTask.value is SampleTask.Idle }
        assertTrue("the pads are kept", vm.project.value.audioTracks.any { it.name == "Pads live" })
        assertTrue("never dismissed, yet gone: « ${vm.notice.value} »", vm.notice.value.orEmpty().contains("Plus de place"))
    }
}
