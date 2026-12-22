package com.pocketstudio.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.ComposeFoundationFlags
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.pocketstudio.app.RealUse.log
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Closing the app never crashes it (LOT-SHELL-1, EC-25). CI saw, twice in the endurance run, the
 * screen's teardown die in Compose: `ArrayIndexOutOfBoundsException at SlotTable.groupSize ←
 * CompositionImpl.dispose ← ReportFragment.onActivityPreDestroyed`. The slot table was already
 * corrupt when the activity went; the suspect is the lazy lists' pausable prefetch composition
 * (on by default since Compose 1.10), which MainActivity turns off.
 *
 * Here: the flag is off once the app has started, and the activity is closed many times while the
 * music plays and lists have been scrolled (prefetch at work), rotated and closed again: the test
 * process dies with the app on any crash.
 */
@RunWith(AndroidJUnit4::class)
class ClosingWhilePlayingTest {
    @get:Rule(order = 0)
    val permissions: GrantPermissionRule = GrantPermissionRule.grant(*RealUse.PERMISSIONS)

    @get:Rule(order = 1)
    // The v2 rule (INST-ProjectGate): v1 recomposed on the worker that set a flow, off the main thread.
    val compose = createEmptyComposeRule()

    private val j = Journey(compose) { log(it) }

    /** One frame of the test's clock: under the v2 rule the screens recompose, and their effects run, only as it moves. */
    private fun frame() {
        if (compose.mainClock.autoAdvance) compose.mainClock.advanceTimeByFrame()
    }

    /** [RealUse.waitFor] with the compose clock moving, as in [JourneyTest]. */
    private fun waitFor(what: String, seconds: Int, condition: () -> Boolean) = RealUse.waitFor(what, seconds, ::frame, condition)

    @After
    fun cleanUp() {
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = true
        RealUse.freshInstall()
    }

    private fun activityOf(scenario: ActivityScenario<MainActivity>): MainActivity {
        lateinit var activity: MainActivity
        scenario.onActivity { activity = it }
        return activity
    }

    @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
    @Test
    fun prefetchCompositionIsNotPausable() {
        ActivityScenario.launch(MainActivity::class.java).use {
            assertFalse(
                "lazy lists must not prefetch in a pausable composition (SlotTable crash at close)",
                ComposeFoundationFlags.isPausableCompositionInPrefetchEnabled,
            )
        }
    }

    @Test
    fun closingWhilePlayingNeverCrashes() {
        assertTrue("native engine must load", NativeEngine.isAvailable)
        RealUse.freshInstall()
        SettingsStore.update(RealUse.app) { it.copy(guideSeen = true, simpleMode = false) }
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = false
        repeat(6) { round ->
            // The music of the round before goes on after its close (the engine outlives the screen):
            // stopped here, so this round's ▶ really starts it again.
            InstrumentationRegistry.getInstrumentation().runOnMainSync { NativeEngine.stop() }
            waitFor("the transport stopped before round $round", 10) { NativeEngine.currentStep() < 0 }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.waitUntil(15_000) { compose.onAllNodesWithTag("intro").fetchSemanticsNodes().isEmpty() }
                compose.waitForIdle()
                for (tag in listOf("welcome_later", "launch_continue")) {
                    if (compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) {
                        compose.onNodeWithTag(tag).performScrollTo().performClick()
                        compose.waitForIdle()
                    }
                }
                j.awaitAny("space_bar", "space_rail", timeoutMs = 20_000)
                // T12-71: a song without a timeline set to stop plays its part once, then stops. This test
                // closes the app while the music plays, so the song is set to start over: it plays on.
                scenario.onActivity { ViewModelProvider(it)[RhythmViewModel::class.java].setSongLoops(true) }
                j.tap(if (j.exists("thumb_play")) "thumb_play" else "top_song")
                waitFor("the transport", 10) { NativeEngine.currentStep() >= 0 }
                j.tap("tab_Live")
                j.await("live_screen")
                j.tap("tab_Structure")
                if (round % 2 == 1) {
                    // A rotation while the music plays. MainActivity handles orientation changes itself
                    // (android:configChanges in the manifest): the same activity stays and its
                    // composition is laid out again in the new orientation, never recreated. So wait
                    // for that same activity, resumed, to carry the new orientation.
                    for ((orientation, wanted) in listOf(
                        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE to Configuration.ORIENTATION_LANDSCAPE,
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT to Configuration.ORIENTATION_PORTRAIT,
                    )) {
                        val old = activityOf(scenario)
                        scenario.onActivity { it.requestedOrientation = orientation }
                        waitFor("the screen turned", 20) {
                            runCatching { scenario.state }.getOrNull() == Lifecycle.State.RESUMED &&
                                activityOf(scenario).let { it === old && it.resources.configuration.orientation == wanted }
                        }
                        j.awaitAny("space_bar", "space_rail", timeoutMs = 20_000)
                    }
                    assertTrue("the music plays on after the rotation", NativeEngine.currentStep() >= 0)
                }
                // A lazy list on screen (« Mes projets », prefetching) when the activity goes.
                j.tap("top_projects")
                j.await("projects")
                compose.waitForIdle()
                log("closing round $round while playing (step ${NativeEngine.currentStep()})")
            } // close(): the activity is destroyed with the music on.
            // The engine lived through the close: its stream still runs and its callbacks go on.
            val before = NativeEngine.streamInfo()
            assertTrue("the audio stream runs after close $round", before.running && !before.nonFinite)
            waitFor("the audio callbacks after close $round", 10) { NativeEngine.streamInfo().callbacks > before.callbacks }
        }
    }
}
