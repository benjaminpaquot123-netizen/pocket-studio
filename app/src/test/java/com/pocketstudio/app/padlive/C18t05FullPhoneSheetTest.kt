package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** Lot C18T-05 (C18-live-75): the take's sheet covers the page's messages, so the full phone is said in the sheet. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class C18t05FullPhoneSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder : ResampleSource {
        @Volatile var state = 0L
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state, if (state >= 1) 96_000L else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(96_000 * 2) { 0.2f }
    }

    private fun waitFor(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never happened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    @Test
    fun aFullPhoneIsSaidInTheSheetOfTheTake() {
        NativeEngine.sink = BenchEngine()
        val id = "c18t05-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Live", tempoBpm = 120.0, padLive = PadLiveSet(home = true)).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val recorder = Recorder()
        vm.padLive.played.sourceForTest = recorder
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {}, fete = { emptyMap() }, welcome = false, welcomed = {})
            }
        }
        vm.padLive.played.press()
        recorder.state = 1
        waitFor { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        compose.onNodeWithTag("padlive_take_unwritten").assertDoesNotExist()
        val samples = File(File(File(app.filesDir, "projects"), vm.projectId), "samples")
        samples.deleteRecursively()
        samples.parentFile?.mkdirs()
        samples.writeText("not a folder")
        vm.padLive.played.placeOnPad(20)
        waitFor { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        compose.mainClock.advanceTimeBy(5_000)
        compose.onNodeWithTag("padlive_take_unwritten").performScrollTo().assertIsDisplayed()
    }
}
