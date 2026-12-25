package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
 * TUTO-4, TUTOA-13 (tour 9, seats t9-21 and t9-25: « le sélecteur de mesure était caché sous l'en-tête », « la puce de
 * la mesure 2 pâle, presque cachée sous l'en-tête « Partie : A » »). Acceptance: when the tutorial speaks of a bar, I
 * see the bar choice whole, not hidden under the « Partie » head (nor in the page's fading top, nor under the panel).
 */
@RunWith(RobolectricTestRunner::class)
@com.pocketstudio.app.GardeTransverse
class T4BarPagesInSightTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.cells = null
        TutoHints.notes = null
        com.pocketstudio.app.learn.SpotChecks.log = null
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun settle() = repeat(30) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }

    /** Why the bar choice is not whole in sight (null: it is). */
    private fun barChoiceHidden(): String? {
        val pages = node("drum_pages")
        val top = pages.positionInWindow.y
        val bottom = top + pages.size.height
        var p: SemanticsNode? = pages.parent
        while (p != null && !p.config.contains(SemanticsProperties.VerticalScrollAxisRange)) p = p.parent
        val page = p ?: return "no scrolled page around it"
        val scrolled = page.config[SemanticsProperties.VerticalScrollAxisRange].value() > 0f
        val fade = if (scrolled) 28f * compose.density.density else 0f
        val pageTop = page.boundsInWindow.top
        if (top < pageTop + fade - 1f) return "top at $top, page from $pageTop (fade ${fade}px): under « Partie » or in the fade" + debug()
        val panel = compose.onAllNodesWithTag("tuto_panel", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInWindow?.top
        if (panel != null && bottom > panel + 1f) return "bottom at $bottom, under the tutorial's panel at $panel"
        return null
    }

    private fun debug(): String {
        fun b(t: String) = compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInWindow?.let { "${it.top}-${it.bottom}" }
        val cells = TutoHints.cells?.second.orEmpty()
        return " [pages ${b("drum_pages")}, panel ${b("tuto_panel")}, cells ${cells.map { "$it:" + b("step_$it") }}, line ${b("tuto_grid_line")}, spots ${com.pocketstudio.app.learn.SpotChecks.log}, step_0 ${b("step_0")}, h ${compose.onRoot().fetchSemanticsNode().size.height}]"
    }

    private fun play(simple: Boolean, lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.Lang.FR, scale: Float = 1f, settled: Boolean = true) {
        com.pocketstudio.app.learn.SpotChecks.log = mutableListOf()
        val target = TutoTarget.of("jump_up")!!
        h.start(simple = simple, lang = lang, scale = scale, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("jump_up", TutoLevel.Pro, current = "snare_do"))
        })
        await("panel") { has("tuto_need") }
        // INST-1 (MS-4): the page settled before the touch, as a user's finger finds it; the reveal must not depend on
        // where the page stood (a settled start left the bar choice under the panel at 130 % and in Dutch).
        if (settled) settle()
        compose.onNodeWithTag("tuto_need").performClick()
        await("2 bars, the grid") { h.vm.project.value.drums.steps == 32 && has("step_0") && has("drum_pages") }
        settle()
        barChoiceHidden()?.let { throw AssertionError("first bar: $it") }
        val cells = TutoHints.cells!!.second
        cells.filter { it < 16 }.forEach { h.vm.toggleStep(it) }
        settle()
        assertTrue(has("tuto_bar_go"))
        compose.onNodeWithTag("tuto_bar_go").performClick()
        await("the second bar shown") { has("step_${cells.first { it >= 16 }}") }
        settle()
        barChoiceHidden()?.let { throw AssertionError("after « Mesure 2 → »: $it") }
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun barChoiceWholeOnAPhone() = play(simple = false)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeAt130() = play(simple = false)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeInSimpleMode() = play(simple = true)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeInItalian() = play(simple = true, lang = com.pocketstudio.model.i18n.Lang.IT)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeInTurkish() = play(simple = true, lang = com.pocketstudio.model.i18n.Lang.TR)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeInDutch() = play(simple = false, lang = com.pocketstudio.model.i18n.Lang.NL)

    /** INST-1: the touch right as the panel shows (the page still moving): the same view in the end. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeAt130TouchedAtOnce() = play(simple = false, settled = false)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeInDutchTouchedAtOnce() = play(simple = false, lang = com.pocketstudio.model.i18n.Lang.NL, settled = false)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
    fun barChoiceWholeAt200() = play(simple = true)

    @Test
    @Config(qualifiers = "w411dp-h914dp-port-xxhdpi", fontScale = 1.3f)
    fun barChoiceWholeOnABigPhone() = play(simple = true, lang = com.pocketstudio.model.i18n.Lang.IT)

    @Test
    @Config(qualifiers = "w360dp-h640dp-port-hdpi", fontScale = 1.3f)
    fun barChoiceWholeOnAShortPhone() = play(simple = true)
}
