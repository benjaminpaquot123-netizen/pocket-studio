package com.pocketstudio.app.onboarding

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.projects.ProjectsViewModel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.time.Duration

/**
 * CHERCHE-18: the phone is full when the first song (the welcome's cards) or the tutorial's song is made: the user is
 * told, and the welcome's cards still answer once room is made. The control: the same touches with room.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class Cherche18TutoPleinTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Volatile private var full = false
    private val made = java.util.concurrent.atomic.AtomicInteger()

    @After
    fun end() = h.finish()

    private fun settle(ms: Long = 1500) {
        var t = 0L
        while (t < ms) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); Thread.sleep(5); t += 50
        }
    }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun tap(tag: String) {
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        settle()
    }

    /** Everything the user can read now, the toasts with it. */
    private fun words(): String {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        return (nodes.flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } } + listOfNotNull(ShadowToast.getTextOfLatestToast())).joinToString(" | ")
    }

    private fun projects() {
        ViewModelProvider(compose.activity)[ProjectsViewModel::class.java].beforeOperationForTest = { what ->
            if (what == "Nouveau projet") { made.incrementAndGet(); if (full) throw java.io.IOException("write failed: ENOSPC (No space left on device)") }
        }
    }
    private fun toldItIsImpossible() = words().let { "impossible" in it || "plein" in it || "libère" in it || "place" in it }

    @Test
    fun bienvenueSurUnTelephonePleinLesCartesRepondentEncore() {
        h.start(firstLaunch = true); projects(); full = true
        tap("welcome_empty"); tap("mode_card_pro"); settle(6000)
        assertTrue("the creation was asked", made.get() == 1)
        assertTrue("the welcome is still there", has("welcome_empty"))
        full = false
        tap("welcome_empty")
        assertTrue("the card answers (« Simple ou Pro ? »)", has("mode_step"))
    }

    @Test
    fun bienvenueSurUnTelephonePleinLeDit() {
        h.start(firstLaunch = true); projects(); full = true
        tap("welcome_empty"); tap("mode_card_pro"); settle(6000)
        assertTrue("the creation was asked", made.get() == 1)
        assertTrue("said why nothing opens: ${words().take(400)}", toldItIsImpossible())
    }

    @Test
    fun leTutoSurUnTelephonePleinLeDit() {
        h.start(launchChoice = true); projects(); full = true
        tap("launch_learn"); tap("mode_card_pro"); tap("tuto_style_house"); settle(6000)
        assertTrue("the creation was asked", made.get() == 1)
        assertTrue("said why no tutorial opens: ${words().take(400)}", toldItIsImpossible())
    }
}
