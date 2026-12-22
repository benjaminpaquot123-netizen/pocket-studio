package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** REP-TUTO-1 in the whole app: T15-Ha (German, bar 2 and the finger), T12-14 (« Annuler »), TUTOB-43 (Rythme from Envoyer). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RepTuto1ScreensTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
        I18n.lang = Lang.FR
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun settle() = repeat(25) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun click(tag: String) { compose.onNodeWithTag(tag, useUnmergedTree = true).performClick(); settle() }
    private fun selected(tag: String) = nodes(tag).any { it.config.getOrNull(SemanticsProperties.Selected) == true }
    private fun text(tag: String) = nodes(tag).flatMap { n -> listOf(n) + n.children }
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString { it.text }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The app on step [id], every step before it made and ticked. */
    private fun start(style: String, level: TutoLevel, id: String, lang: Lang, simple: Boolean = level == TutoLevel.Facile) {
        val target = TutoTarget.of(style)!!
        val before = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.takeWhile { it.id != id }
        h.start(simple = simple, lang = lang, build = {
            var p = target.blank()
            for (s in before) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = before.map { it.id }.toSet(), current = id))
        })
        await("$id: the panel") { has("tuto_panel") }
        settle()
    }

    /** T15-Ha: one step of chapters 3 and 4 in German: its bar 2 reached by its button, its cells and its finger there. */
    private fun bar2InGerman(id: String) {
        start("jump_up", TutoLevel.Pro, id, Lang.DE)
        if (has("tuto_need")) click("tuto_need") else click("tuto_do")
        await("$id: its dotted cells") { TutoHints.cells?.second?.isNotEmpty() == true && has("drum_pages") }
        settle()
        val cells = TutoHints.cells!!.second
        assertTrue("$id: a dotted cell of bar 1 in sight", cells.any { it < 16 && has("step_$it") })
        assertTrue("$id: cells on the bar 2: $cells", cells.any { it >= 16 })
        assertTrue("$id: no way to bar 2", has("tuto_bar_go"))
        val said = text("tuto_bar_go")
        assertTrue("$id: « $said »", said.startsWith("Takt 2 · ") && said.endsWith(" →"))
        assertEquals("$id: « $said » counts the cells", cells.count { it in 16..31 }, Regex("· (\\d+)").find(said)!!.groupValues[1].toInt())
        click("tuto_bar_go")
        val next = cells.filter { it >= 16 }
        assertTrue("$id: bar 2 not shown", next.all { has("step_$it") })
        // « Montre-moi » : the finger shows where to touch, on a cell of the step.
        if (!has("tuto_show")) click("tuto_fold")
        assertTrue("$id: « Montre-moi » not there", has("tuto_show"))
        compose.onNodeWithTag("tuto_show", useUnmergedTree = true).performClick()
        var onCell = false
        await("$id: the finger on a dotted cell") {
            val tip = nodes("tuto_finger_tip").firstOrNull()?.boundsInRoot
            if (tip != null && cells.any { c -> nodes("step_$c").any { it.boundsInRoot.overlaps(tip) } }) onCell = true
            onCell
        }
    }

    @Test fun germanSnare() = bar2InGerman("snare_do")
    @Test fun germanClap() = bar2InGerman("clap_do")
    @Test fun germanHat() = bar2InGerman("hat_do")
    @Test fun germanPerc() = bar2InGerman("perc_do")

    /** T12-14: the example asked for in the app: the song as it was, « Annuler » still grey. */
    @Test
    fun theExampleLeavesTheSongAndUndoAlone() {
        start("techno", TutoLevel.Facile, "ref", Lang.FR)
        val before = h.vm.project.value
        val undo = nodes("top_undo").any { it.config.getOrNull(SemanticsProperties.Disabled) == null }
        assertTrue("the example's button", has("tuto_listen"))
        click("tuto_listen")
        settle()
        assertEquals(before, h.vm.project.value)
        assertEquals("« Annuler » changed", undo, nodes("top_undo").any { it.config.getOrNull(SemanticsProperties.Disabled) == null })
        assertTrue("« Annuler » lit", !has("top_undo") || !undo)
    }

    /** TUTOB-43: on Envoyer, « Suivant » then « Je le fais » of a drum step: the Rythme tab is the one shown. */
    private fun rhythmFromSend(lang: Lang) {
        start("techno", TutoLevel.Facile, "kick_hear", lang, simple = true)
        click("tab_simple_Envoyer")
        assertTrue("on Envoyer", selected("tab_simple_Envoyer"))
        if (!has("tuto_next_big") && !has("tuto_next")) click("tuto_fold")
        click(if (has("tuto_next_big")) "tuto_next_big" else "tuto_next")
        if (!has("tuto_do") && !has("tuto_need")) click("tuto_fold")
        click(if (has("tuto_do")) "tuto_do" else "tuto_need")
        assertTrue("${lang.code}: Rythme is not shown", selected("tab_simple_Rythme") && !selected("tab_simple_Envoyer"))
        assertTrue("${lang.code}: no grid", has("drum_pages") || has("step_0"))
    }

    @Test fun rhythmFromSendInFrench() = rhythmFromSend(Lang.FR)
    @Test fun rhythmFromSendInGerman() = rhythmFromSend(Lang.DE)
}
