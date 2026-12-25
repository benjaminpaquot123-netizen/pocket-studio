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
@com.pocketstudio.app.GardeTransverse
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

    private fun awaitTutoTick(before: Int) {
        val end = System.currentTimeMillis() + 20_000
        var clock = 0L
        while (TutoHints.ticked == before) {
            check(System.currentTimeMillis() < end) { "the tutorial never saw the hit (step $before ticks)" }
            if (clock < 1_000) { idle(10); clock += 10 }
            compose.waitForIdle()
            Thread.sleep(10)
        }
    }

    private fun settle(times: Int = 30) = repeat(times) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }

    /** [ticks]: the hit alone ticks the tutorial's step (Débutant); in Pro the step asks more, nothing ticks. */
    private fun ghost(level: TutoLevel, simple: Boolean, ticks: Boolean) {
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
        val ticksBefore = TutoHints.ticked
        compose.onNodeWithTag("step_$ghost", useUnmergedTree = true).performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("no hit put", h.vm.project.value.drums.lanes[lane].hits[ghost] != null)
        // The menu is there at once, and still there once the tutorial has seen the hit (seconds later).
        assertTrue("the force menu did not open on the first long press", has("roll_menu"))
        // BANC-INST-5 (CI 1116): the tutorial looks at the hit on a real thread, so its tick is waited for in real time
        // while the clock moves at most 1 s (the sheet keeps through one tick within 1.5 s of it, as on a phone where
        // that look takes milliseconds); settle() alone ran the clock past that window on a busy runner.
        if (ticks) awaitTutoTick(ticksBefore)
        settle(40)
        assertTrue("the force menu closed by itself after the first long press (step ${TutoHints.ticked} ticks)", has("roll_menu"))
        // In Pro nothing ticks on the hit alone (so the sheet's one-tick window is never at stake there).
        if (!ticks) assertTrue("Pro ticked on the hit alone (step ${TutoHints.ticked} ticks)", TutoHints.ticked == ticksBefore)
    }

    @Test
    fun ghostMenuOpensFirstTimePro() = ghost(TutoLevel.Pro, simple = false, ticks = false)

    @Test
    fun ghostMenuOpensFirstTimeBeginner() = ghost(TutoLevel.values().first(), simple = false, ticks = true)
}
