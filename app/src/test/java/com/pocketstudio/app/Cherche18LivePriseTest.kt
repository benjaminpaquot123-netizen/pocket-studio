package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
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
