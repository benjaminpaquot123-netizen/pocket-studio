package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-p57-2: « Je pose deux fois de suite puis je quitte : les deux restent ; une perf finie dans la page Live m'est proposée au retour. » */
@RunWith(RobolectricTestRunner::class)
class P57DeuxPosesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private lateinit var id: String
    private var store = ViewModelStore()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        id = project()
    }

    @After
    fun tearDown() {
        store.clear()
        ClosingSaves.awaitIdleBlocking(10_000)
        NativeEngine.sink = null
    }

    private fun project(): String = ("p57-" + System.nanoTime()).also { ProjectStore(File(app.filesDir, "projects")).save(it, PadLive.newProject().sanitized()) }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(40) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    /** The project [which] opened, the one before closed (its screens and their work gone). */
    private fun open(which: String): RhythmViewModel {
        store.clear()
        ClosingSaves.awaitIdleBlocking(10_000)
        store = ViewModelStore()
        CurrentProject.set(app, which)
        return RhythmViewModel(app).also {
            it.livePadsSoundingForTest = emptySet()
            store.put("rhythm", it)
        }
    }

    private fun record(vm: RhythmViewModel) {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / vm.project.value.tempoBpm * 48_000).toInt())
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    private fun onAPad(vm: RhythmViewModel) = vm.project.value.live.all.count { it?.name?.startsWith("Ma prise") == true }

    /** A folder slow to be written in: a new sound waits for [free]. */
    private class SlowFolder(dir: File, val free: java.util.concurrent.CountDownLatch) : File(dir.path) {
        override fun mkdirs(): Boolean {
            free.await(20, java.util.concurrent.TimeUnit.SECONDS)
            return super.mkdirs()
        }
    }

    /** No sound of [vm] is written on the phone while [body] runs (a take still is, in its own folder). */
    private fun whileThePhoneIsBusy(vm: RhythmViewModel, body: () -> Unit) {
        val free = java.util.concurrent.CountDownLatch(1)
        val dir = com.pocketstudio.app.rhythm.PadSamples::class.java.getDeclaredField("dir").apply { isAccessible = true }
        dir.set(vm.padSamples, SlowFolder(dir.get(vm.padSamples) as File, free))
        try {
            body()
        } finally {
            free.countDown()
        }
    }

    /** Two takes placed one after the other, neither written yet when [then] runs. */
    private fun twoPlaced(then: (RhythmViewModel) -> Unit = {}): RhythmViewModel {
        val vm = open(id)
        record(vm)
        val page = vm.padLive.played
        whileThePhoneIsBusy(vm) {
            assertTrue(page.placeOnPad())
            record(vm)
            assertTrue(page.placeOnPad())
            assertEquals("control: none is written yet", 0, onAPad(vm))
            then(vm)
        }
        return vm
    }

    /** The takes of [vm]: on a pad, or waiting (each shown in turn, put on a pad here). */
    private fun found(vm: RhythmViewModel): Int {
        settle()
        repeat(3) {
            if (vm.padLive.played.ui.value is PlayedTakeUi.Done) {
                val before = onAPad(vm)
                assertTrue(vm.padLive.played.placeOnPad())
                waitFor("a take that waited, on its pad") { onAPad(vm) > before }
                settle()
            }
        }
        return onAPad(vm)
    }

    @Test
    fun twoTakesPlacedThenLeftAreBothKept() {
        twoPlaced { store.clear() }
        assertEquals("takes left of the two", 2, found(open(id)))
    }

    @Test
    fun twoTakesPlacedInARowTakeTwoPadsAndTwoNames() {
        val vm = twoPlaced()
        settle()
        waitFor("the takes on their pads") { onAPad(vm) > 0 }
        settle()
        assertEquals("pads with a take", 2, onAPad(vm))
        assertEquals("a name each", 2, vm.project.value.live.all.mapNotNull { it?.name }.filter { it.startsWith("Ma prise") }.toSet().size)
    }

    /** Second half (S-50-4 did it): the perf ended while Pad Live is not shown is offered when it opens. */
    @Test
    fun aPerfEndedOnTheLivePageIsOffered() {
        val vm = open(id)
        assertTrue("control: Pad Live is not shown", !vm.padLive.shown)
        vm.session.edit { p -> p.copy(song = List(2) { com.pocketstudio.model.SongPart(0) }) }
        vm._take.value = com.pocketstudio.app.live.TakeUi.Done(2, 0, 2)
        settle()
        vm._take.value = com.pocketstudio.app.live.TakeUi.Ready
        settle()
        assertNotNull("not offered", KeptPerf.follow(vm.projectId, vm.take.value, vm.project.value.song))
        KeptPerf.forget(vm.projectId)
    }

    /** The pad filled while the take is written: what was put there stays, the take goes to another one. */
    @Test
    fun aPadFilledMeanwhileIsNotCovered() {
        val vm = open(id)
        record(vm)
        val pad = vm.padLive.played.emptyPad()!!
        whileThePhoneIsBusy(vm) {
            assertTrue(vm.padLive.played.placeOnPad())
            vm.session.edit { p -> p.copy(live = p.live.withAt(pad, com.pocketstudio.model.LiveClip("mine.wav", "À moi", 4))) }
        }
        waitFor("the take on a pad") { onAPad(vm) > 0 }
        assertEquals("what I put there", "À moi", vm.project.value.live.at(pad)?.name)
    }
}
