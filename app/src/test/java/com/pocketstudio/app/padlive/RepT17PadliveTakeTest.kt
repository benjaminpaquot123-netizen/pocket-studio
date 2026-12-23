package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot REP-T17-PADLIVE: the word of a take that waits for the music, and the pad said empty for it. */
@RunWith(RobolectricTestRunner::class)
class RepT17PadliveTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long = 7L
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) 1_000L else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(2_000)
    }

    private val recorder = Recorder()
    private lateinit var vm: RhythmViewModel

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.played.sourceForTest = recorder
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun armedAndTold() {
        vm.padLive.played.press()
        assertEquals(PlayedTakeUi.Armed, vm.padLive.played.ui.value)
        vm.padLive.played.hitWithoutBars()
        assertNotNull(vm.padLive.played.message.value)
    }

    /** T17-130: the bars count, « appuie sur ▶ Jouer » is gone. */
    @Test
    fun theWordToPressPlayLeavesWhenTheBarsCount() {
        armedAndTold()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        assertNull(vm.padLive.played.message.value)
        vm.padLive.played.cancel()
    }

    /** T17-130: given up before the music, the word goes too. */
    @Test
    fun theWordToPressPlayLeavesWithTheTake() {
        armedAndTold()
        vm.padLive.played.cancel()
        assertNull(vm.padLive.played.message.value)
    }

    private fun full(page: Int, pads: LivePads) =
        PadLive.placed(pads, page, List(PadLive.PAGE_SIZE) { LiveClip("s$page-$it.wav", "S$it", 4) })

    /** T17-87: page A full, page B keeps its pack in reserve: a pad there is not « le pad vide » (nor a take that keeps the pack out). */
    @Test
    fun aPadThatWillPlayIsNotSaidEmpty() {
        var pads = full(0, LivePads())
        pads = full(2, pads)
        // Page D's first pad is taken: that page stays as it is, its second pad is really empty.
        val d = PadLive.pad(3, 0)
        pads = pads.withAt(d, LiveClip("d.wav", "D", 4))
        vm.session.edit { it.copy(live = pads, padLive = PadLiveSet(home = true)) }
        assertEquals(PadLive.pad(3, 1), vm.padLive.played.emptyPad())
    }

    /** T17-87: out of a « Live » project no page fills itself: the first empty pad is on page B. */
    @Test
    fun outOfALiveProjectPageBIsReallyEmpty() {
        vm.session.edit { it.copy(live = full(0, LivePads()), padLive = PadLiveSet()) }
        assertEquals(PadLive.pad(1, 0), vm.padLive.played.emptyPad())
    }

    /** T17-87: only reserved pages are left: the take still finds a pad. */
    @Test
    fun theTakeStillFindsAPadWhenOnlyReservedPagesAreLeft() {
        vm.session.edit { it.copy(live = full(0, LivePads()), padLive = PadLiveSet(home = true)) }
        assertEquals(PadLive.pad(1, 0), vm.padLive.played.emptyPad())
    }
}
