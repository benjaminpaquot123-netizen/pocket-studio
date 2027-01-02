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
 * P-20, R-T1801-prise: « Une prise pas encore posée n'est jamais remplacée par celle d'un autre projet sans que l'appli me le
 * dise. »
 */
@RunWith(RobolectricTestRunner::class)
class P20TakeKeptTest {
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

    private fun project(): String = ("p20-" + System.nanoTime()).also { ProjectStore(File(app.filesDir, "projects")).save(it, PadLive.newProject().sanitized()) }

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

    @Test
    fun aTakeWaitingInEachOfThreeProjectsIsStillThereInEachOfThem() {
        val all = listOf(id, project(), project())
        all.forEach { record(open(it)) }
        for (which in all) {
            val vm = open(which)
            // Read back from the phone, off the main thread.
            waitFor("the take of project ${all.indexOf(which)}") { vm.padLive.played.ui.value == PlayedTakeUi.Done(2) }
            assertTrue(vm.padLive.played.placeOnPad())
            waitFor("on its pad") { onAPad(vm) == 1 }
        }
    }
}
