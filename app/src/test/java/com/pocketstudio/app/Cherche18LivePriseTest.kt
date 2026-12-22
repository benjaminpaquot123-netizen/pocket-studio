package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveFxSettings
import com.pocketstudio.model.LivePadTake
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone live: red proofs on the Live take (effects waiting for a line, pads changed meanwhile, limits said). */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePriseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** In the engine's place for the sounds (their handles only). */
    private class Sink : com.pocketstudio.engine.CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: com.pocketstudio.engine.CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            com.pocketstudio.engine.ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @org.junit.After
    fun noSink() {
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun recording(clip: LiveClip? = null): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        if (clip != null) vm.session.edit { p -> p.copy(live = p.live.withAt(0, clip)) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        return vm
    }

    private fun chop(vm: RhythmViewModel): List<Float> {
        val t = AutoTarget.live(AutoTarget.LIVE_CHOP)
        return vm.project.value.automation.firstOrNull { it.target == t }?.songCurve(16) ?: List(16) { 0f }
    }

    /** « Tout remettre » while an effect waits for its beat: nothing was heard, nothing is written. */
    @Test
    fun resetWhileAnEffectWaitsWritesNothing() {
        val vm = recording()
        vm.setLiveFxSettings(LiveFxSettings(grid = LiveFxSettings.GRID_BEAT))
        vm.takeClockForTest = 37
        vm.liveHold(AutoTarget.LIVE_CHOP, true)
        vm.takeClockForTest = 38
        vm.liveResetAll()
        for (s in 39..48) { vm.takeClockForTest = s; vm.tickPerformance() }
        vm.takeClockForTest = 60
        vm.togglePerformance()
        val c = chop(vm)
        assertEquals("the effect never sounded: $c", 0f, c.max())
    }

    /** A pad emptied during a take: what it played before stays in the take. */
    @Test
    fun aPadClearedDuringATakeKeepsWhatItPlayed() {
        val vm = recording(LiveClip("x.wav", "Batterie", beats = 4))
        vm.takeClockForTest = 20
        vm.toggleLive(0)
        vm.takeClockForTest = 40
        vm.clearLive(0)
        vm.takeClockForTest = 60
        vm.togglePerformance()
        assertEquals(1, vm.padSpansForTest?.size)
        assertEquals(32.0, vm.padSpansForTest!!.first().from, 1e-9)
    }

    /** Two « Coup » pads of a same « Un seul à la fois » group: the one ringing is cut, never played again. */
    @Test
    fun aHitOfTheSameGroupIsNotPlayedAgain() {
        val vm = recording()
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("a.wav", "Un", 1, oneShot = true, group = 1)).withAt(1, LiveClip("b.wav", "Deux", 1, oneShot = true, group = 1))) }
        vm.livePadsSoundingForTest = setOf(0)
        vm.takeClockForTest = 21
        vm.padLive.touch(1, true)
        vm.padLive.touch(1, false)
        vm.takeClockForTest = 60
        vm.togglePerformance()
        val spans: List<LivePadTake.Span> = vm.padSpansForTest.orEmpty()
        assertEquals("only the pad touched: $spans", listOf(1), spans.map { it.pad })
    }

    /** « Remplacer » chosen while armed: the long song it replaces no longer counts in the parts left. */
    @Test
    fun replacingALongSongDoesNotSayTheSongIsFull() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(song = List(SongPart.MAX_PARTS - 1) { SongPart(0, 1) }) }
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.setTakeAppend(true)
        vm.togglePerformance()
        vm.setTakeAppend(false)
        vm.takeClockForTest = 16
        vm.tickPerformance()
        vm.takeClockForTest = 20
        vm.tickPerformance()
        assertNull((vm.take.value as TakeUi.Recording).warning)
    }

    /** A loop of another tempo, stretched live, is stretched in « Pads live » too: its last beat stays on the beat. */
    @Test
    fun aLoopOfAnotherTempoStaysOnTheBeatInTheTake() {
        com.pocketstudio.engine.NativeEngine.sink = Sink()
        val vm = recording()
        val rate = 48_000
        val own = 90.0
        val beat = (60.0 / own * rate).toInt()
        // Four beats at 90 BPM: a short burst on the third beat only.
        val pcm = Pcm(FloatArray(beat * 4) { k -> if (k - 2 * beat in 0 until 480) 0.8f else 0f }, 1, rate)
        val (sample, prepared) = vm.padSamples.add(pcm, "Boucle")
        vm.padSamples.register(prepared)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip(sample.file, "Boucle", 4, oneShot = false, bpm = own))) }
        vm.takeClockForTest = 16
        vm.toggleLive(0)
        vm.takeClockForTest = 48
        vm.togglePerformance()
        val end = System.currentTimeMillis() + 10_000
        while (vm.project.value.audioTracks.none { it.clip?.song == true } && System.currentTimeMillis() < end) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(20)
        }
        val written = vm.padSamples.read(vm.project.value.audioTracks.first { it.clip?.song == true }.clip!!.file)
        val first = (0 until written.frames).first { kotlin.math.abs(written.data[it * written.channels]) > 0.1f }
        val beats = first / (60.0 / vm.project.value.tempoBpm * rate)
        assertEquals("the burst of beat 3, in beats from the take's start (tempo ${vm.project.value.tempoBpm})", 2.0, beats, 0.1)
    }

    /** A loop tapped just before ●, still waiting for its line: it plays in the take, so it is in the take. */
    @Test
    fun aLoopWaitingWhenRecordIsPressedIsInTheTake() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("x.wav", "Boucle", beats = 4))) }
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.toggleLive(0)
        val f = RhythmViewModel::class.java.getDeclaredField("_liveStates").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val states = f.get(vm) as MutableStateFlow<List<Int>>
        states.value = states.value.mapIndexed { i, s -> if (i == 0) 1 else s }  // the engine: waiting for step 16
        vm.takeClockForTest = 7
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        vm.takeClockForTest = 48
        vm.togglePerformance()
        assertEquals("the loop started with the take", listOf(0), vm.padSpansForTest.orEmpty().map { it.pad })
    }
}
