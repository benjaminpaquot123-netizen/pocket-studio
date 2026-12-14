package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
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
 * Lot L01, TUTOA-25 (t9-17: detroit, Pro, pt-BR, 360 dp, 200 %): « Eu faço » scrolled only down to « Contagem »; the
 * Swing's slider stayed under the tuto's panel, seven scrolls to reach it. Acceptance: « Je le fais » amène le réglage
 * Swing sous mon doigt, au-dessus du panneau.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
class L01SwingAboveThePanelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun tap(tag: String) { compose.onNodeWithTag(tag, useUnmergedTree = true).performClick(); settle() }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    @Test
    fun doItBringsTheSwingAboveThePanel() {
        val target = TutoTarget.of("detroit")!!
        val steps = TutoCourse.of("detroit")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        h.start(simple = false, lang = Lang.PT_BR, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == "swing") break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("detroit", TutoLevel.Pro, current = "swing"))
        })
        await("the panel") { has("tuto_panel") }
        settle()
        tap(listOf("tuto_do", "tuto_do_folded").first { has(it) })
        settle()
        await("the swing") { has("swing_plus") }
        settle()
        val panel = node("tuto_panel").boundsInRoot.top
        val slider = listOf("swing_minus", "swing_plus").map { node(it).boundsInRoot }
        assertTrue("the Swing's controls at $slider, the panel from $panel", slider.all { it.top >= 0f && it.bottom <= panel + 1f })
    }
}
