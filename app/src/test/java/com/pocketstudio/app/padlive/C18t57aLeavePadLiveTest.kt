package com.pocketstudio.app.padlive

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.PadLive
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-live-119: leaving Pad Live ends the take of what is played, as « ● » does, and keeps it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18t57aLeavePadLiveTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After fun end() {
        runCatching { h.vm.padLive.played.cancel() }
        NativeEngine.sink = null
        h.finish()
    }

    private class Recorder : ResampleSource {
        @Volatile var state = 0
        @Volatile var stops = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long) = longArrayOf(state.toLong(), if (state >= 1) 300_000L else 0L)
        override fun stop(handle: Long) { stops++; state = 2 }
        override fun finish(handle: Long) = FloatArray(600_000) { 0.1f }
    }

    @Test
    fun leavingPadLiveEndsTheTakeOfWhatIsPlayed() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = true, launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        val door = compose.onNodeWithTag("launch_continue")
        runCatching { door.performScrollTo() }
        door.performClick()
        h.awaitTag("padlive_back")
        val recorder = Recorder()
        val played = h.vm.padLive.played
        played.sourceForTest = recorder
        compose.runOnUiThread { played.press() }
        recorder.state = 1
        assertTrue("it records", shell.reached(10_000) { played.ui.value is PlayedTakeUi.Recording })
        compose.onNodeWithTag("padlive_back").performClick()
        compose.waitUntil(10_000) { compose.onAllNodes(androidx.compose.ui.test.hasTestTag("padlive_back")).fetchSemanticsNodes().isEmpty() }
        val ended = shell.reached(5_000) { played.ui.value !is PlayedTakeUi.Recording }
        assertTrue("the take stops with the page: ${played.ui.value}", ended && recorder.stops == 1)
        assertTrue("and it is kept: ${played.ui.value}", shell.reached(10_000) { played.ui.value is PlayedTakeUi.Done })
    }
}
