package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * TUTO-4, TUTOA-57 (tour 6, seat Bb-4 #36: « l'appui long sur la case pointillée pose un coup à 100 % sans menu ; un
 * 2e appui long ouvre le menu »). Acceptance: when I long press a dotted cell, the force menu opens the first time,
 * and stays open until I choose, in the real app with the tutorial running.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-xxhdpi")
class T4GhostLongPressMenuTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.cells = null
        TutoHints.longPress = emptySet()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun settle(times: Int = 30) = repeat(times) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }

    private fun ghost(level: TutoLevel, simple: Boolean, lateLook: Boolean = false) {
        val target = TutoTarget.of("techno")!!
        h.start(simple = simple, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", level, current = "clap_do"))
        })
        await("the dotted cells") { TutoHints.cells != null || has("tuto_need") }
        if (TutoHints.cells == null) {
            compose.onNodeWithTag("tuto_need").performClick()
            await("the dotted cells") { TutoHints.cells != null }
        }
        settle()
        val lane = TutoHints.cells!!.first
        val ghost = TutoHints.longPress.ifEmpty { setOf(TutoHints.cells!!.second.max()) }.first()
        TutoHints.cells!!.second.filter { it != ghost }.forEach { h.vm.toggleStep(it) }
        settle()
        assertTrue("the ghost's cell not shown", has("step_$ghost"))
        compose.onNodeWithTag("step_$ghost", useUnmergedTree = true).performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("no hit put", h.vm.project.value.drums.lanes[lane].hits[ghost] != null)
        // The menu is there at once, and still there once the tutorial has seen the hit (seconds later).
        assertTrue("the force menu did not open on the first long press", has("roll_menu"))
        // Probe (BANC-INST-5): the tutorial's look runs on a real thread; on a busy runner the test's clock ran past the
        // sheet's window before that look's tick came back.
        if (lateLook) { idle(2_000); Thread.sleep(1_000) }
        settle(40)
        assertTrue("the force menu closed by itself after the first long press (step ${TutoHints.ticked} ticks)", has("roll_menu"))
    }

    @Test
    fun ghostMenuOpensFirstTimePro() = ghost(TutoLevel.Pro, simple = false)

    @Test
    fun probeLateLook() = ghost(TutoLevel.values().first(), simple = false, lateLook = true)

    @Test
    fun ghostMenuOpensFirstTimeBeginner() = ghost(TutoLevel.values().first(), simple = false)
}
