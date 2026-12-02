package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.getOrNull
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
 * Tour 11, G1 (seat Bd: house, Mode simple, chapter 6 « Le piano », step 3/3; pt-BR, 360 dp, 130 %): « Les accords à
 * toucher restent visibles au-dessus de la carte du tuto. » The panel, opened again on the step, covered the whole roll:
 * its room was kept for the drum grid's cells and the knobs, never for the roll's dotted notes.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class T11G1ChordsAboveThePanelTest {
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
    private fun foldSays() = node("tuto_fold").let { n -> (listOf(n) + n.children) }
        .firstNotNullOfOrNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.firstOrNull() }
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
    fun theChordsStayAboveTheOpenPanel() {
        val target = TutoTarget.of("house")!!
        val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        h.start(simple = true, lang = Lang.PT_BR, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == "pad_end") break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, current = "pad_end"))
        })
        await("the panel") { has("tuto_panel") || has("tuto_fold") }
        // As the seat did: the panel folded, to the step's notes from its folded row, then opened again over them.
        await("the fold") { has("tuto_fold") }
        if (foldSays() == "Recolher") tap("tuto_fold")
        if (!has("piano_roll")) tap(listOf("tuto_go_folded", "tuto_need_folded", "tuto_do_folded", "tuto_go", "tuto_need", "tuto_do").first { has(it) })
        await("the notes") { has("piano_roll") }
        settle()
        await("the fold") { has("tuto_fold") }
        assertTrue("the panel not folded: ${foldSays()}", foldSays() == "Expandir")
        tap("tuto_fold")
        settle()
        val current = PrefsTutoStore(h.app).load(h.vm.projectId)?.current
        assertTrue("not on pad_end: $current", current == "pad_end")
        val roll = compose.onAllNodesWithTag("roll_view", useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.maxByOrNull { it.height } ?: androidx.compose.ui.geometry.Rect.Zero
        val panel = node("tuto_panel").boundsInRoot.top
        val dp = compose.activity.resources.displayMetrics.density
        val shown = (minOf(roll.bottom, panel) - maxOf(roll.top, 0f)) / dp
        assertTrue("the roll at $roll, the panel from $panel: ${shown.toInt()} dp of the roll above it", shown >= MIN_ROLL_DP)
    }

    private companion object {
        /** About a chord's rows (a triad spans a fifth: 8 rows) at the roll's smallest zoom. */
        const val MIN_ROLL_DP = 72f
    }
}
