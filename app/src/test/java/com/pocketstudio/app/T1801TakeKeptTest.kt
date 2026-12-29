package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.padlive.ResampleSource
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLive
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

/**
 * T18-01, point 3: « Sortir de Pad Live pendant le placement d'une prise : la prise ne doit ni se perdre ni rester à moitié
 * posée, et l'écran le dit. » and V2-136, « la même perte en ouvrant un autre projet ».
 */
@RunWith(RobolectricTestRunner::class)
class T1801TakeKeptTest {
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

    private fun project(): String = ("t1801-" + System.nanoTime()).also { ProjectStore(File(app.filesDir, "projects")).save(it, PadLive.newProject().sanitized()) }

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
    private fun inABrick(vm: RhythmViewModel) = vm.project.value.audioTracks.count { it.clip?.name?.startsWith("Ma prise") == true }

    @Test
    fun aTakeWaitingIsStillThereAfterAnotherProject() {
        record(open(id))
        val other = open(project())
        assertEquals("a take of another project", PlayedTakeUi.Ready, other.padLive.played.ui.value)
        val back = open(id)
        assertEquals("the take is lost", PlayedTakeUi.Done(2), back.padLive.played.ui.value)
        assertTrue(back.padLive.played.placeOnPad())
        waitFor("on its pad") { onAPad(back) == 1 }
        // Placed: it does not come back.
        open(project())
        assertEquals(PlayedTakeUi.Ready, open(id).padLive.played.ui.value)
    }

    @Test
    fun aPadPlacementCutByTheProjectClosingGivesTheTakeBack() {
        val vm = open(id)
        record(vm)
        assertTrue(vm.padLive.played.placeOnPad())
        val back = open(id)
        settle()
        val waits = back.padLive.played.ui.value is PlayedTakeUi.Done
        assertEquals("on its pad or waiting, once (pads ${onAPad(back)}, waiting $waits)", 1, onAPad(back) + if (waits) 1 else 0)
        if (waits) assertNotNull("not said", back.padLive.played.unwritten.value)
    }

    @Test
    fun aBrickPlacementCutByTheProjectClosingGivesTheTakeBack() {
        val vm = open(id)
        record(vm)
        assertTrue(vm.padLive.played.placeInBrick())
        val back = open(id)
        settle()
        val waits = back.padLive.played.ui.value is PlayedTakeUi.Done
        assertEquals("in its brick or waiting, once (bricks ${inABrick(back)}, waiting $waits)", 1, inABrick(back) + if (waits) 1 else 0)
        if (waits) assertNotNull("not said", back.padLive.played.unwritten.value)
    }

    @Test
    fun aTakeThrownAwayDoesNotComeBack() {
        val vm = open(id)
        record(vm)
        vm.padLive.played.cancel()
        assertEquals(PlayedTakeUi.Ready, open(id).padLive.played.ui.value)
    }

    /** Pad Live left while the take is being put on its pad: it goes on, and the screen one lands on says where it is. */
    @Test
    fun leftWhileItIsPlacedTheScreenSaysWhereItIs() {
        for (brick in listOf(false, true)) {
            val vm = open(project())
            vm.padLive.shown = true
            record(vm)
            assertTrue(if (brick) vm.padLive.played.placeInBrick() else vm.padLive.played.placeOnPad())
            vm.padLive.shown = false
            waitFor("placed") { onAPad(vm) + inABrick(vm) == 1 }
            settle()
            val said = vm.notice.value
            assertTrue("brick $brick, said: $said", said != null && said.startsWith("Ta prise est"))
            assertNull("said a second time in Pad Live", vm.padLive.played.message.value)
        }
    }

    /** Witness: Pad Live on screen, it says it itself. */
    @Test
    fun inPadLiveItIsSaidThereOnly() {
        val vm = open(id)
        vm.padLive.shown = true
        record(vm)
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("placed") { onAPad(vm) == 1 }
        settle()
        assertTrue(vm.padLive.played.message.value.orEmpty().startsWith("Ta prise est"))
        assertNull(vm.notice.value)
    }
}
