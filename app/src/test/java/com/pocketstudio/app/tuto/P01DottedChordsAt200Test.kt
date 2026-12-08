package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.track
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
 * Lot P01, SONS-58 (tour 9 control seats t9-17 pt-BR detroit Pro and t9-29 hi grime simple, 360 dp phone at 200 %):
 * « Quand le tuto me demande l'accord en pointillé, je peux le toucher et il se pose ; « Montre-moi » le montre. »
 * The seats saw the chords' keyboard squeezed into ~90 px under the panel. On the chords' step, once at the notes,
 * the roll keeps a chord's rows in sight above the panel.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-port-hdpi", fontScale = 2.0f)
class P01DottedChordsAt200Test {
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

    private fun rollShownAbovePanel(style: String, level: TutoLevel, simple: Boolean, lang: Lang): Float {
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        h.start(simple = simple, lang = lang, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == "pad_do") break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, current = "pad_do"))
        })
        await("the panel") { has("tuto_panel") || has("tuto_fold") }
        if (!has("piano_roll")) tap(listOf("tuto_go_folded", "tuto_need_folded", "tuto_do_folded", "tuto_go", "tuto_need", "tuto_do").first { has(it) })
        await("the notes") { has("piano_roll") }
        settle()
        val current = PrefsTutoStore(h.app).load(h.vm.projectId)?.current
        assertTrue("not on pad_do: $current", current == "pad_do")
        val roll = compose.onAllNodesWithTag("roll_view", useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.maxByOrNull { it.height }
            ?: androidx.compose.ui.geometry.Rect.Zero
        val panelTag = listOf("tuto_panel", "tuto_compact").firstOrNull { has(it) }
        assertTrue("no tuto panel on screen at pad_do", panelTag != null)
        val panel = node(panelTag!!).boundsInRoot.top
        val metrics = compose.activity.resources.displayMetrics
        return (minOf(roll.bottom, panel, metrics.heightPixels.toFloat()) - maxOf(roll.top, 0f)) / metrics.density
    }

    /**
     * The seat's own gesture: a touch on the bottom dotted note of the first chord still to write, where the roll draws
     * it, writes that whole chord (« appuie sur la note pointillée du bas de chaque accord : l'accord entier se pose »).
     */
    private fun touchTheFirstDottedChord(style: String, level: TutoLevel, simple: Boolean, lang: Lang) {
        rollShownAbovePanel(style, level, simple, lang)
        val target = TutoTarget.of(style)!!
        val step = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.first { it.id == "pad_do" }
        val (track, all) = TutoChecks.ghostNotes(step, h.vm.project.value, target)!!
        fun written() = h.vm.project.value.track(track).notes.notes.map { it.pitch to it.start }.toSet()
        val start = all.map { it.start }.filter { s -> all.any { it.start == s && (it.pitch to it.start) !in written() } }.min()
        val chord = all.filter { it.start == start }
        assertTrue("pad_do's first dotted chord has several notes: $chord", chord.size >= 2)
        val bottom = chord.minBy { it.pitch }
        val grid = node("piano_roll").boundsInRoot
        val steps = h.vm.project.value.track(track).notes.steps
        val stepPx = grid.width / steps
        val row = node("roll_key_${bottom.pitch}").boundsInRoot
        val at = androidx.compose.ui.geometry.Offset(grid.left + stepPx * (bottom.start / com.pocketstudio.model.NoteClip.TICKS_PER_STEP + 0.5f), row.center.y)
        val view = compose.onAllNodesWithTag("roll_view", useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.maxBy { it.height }
        val panel = node(listOf("tuto_panel", "tuto_compact").first { has(it) }).boundsInRoot.top
        val rows = (24..108).filter { has("roll_key_$it") }.map { it to node("roll_key_$it").boundsInRoot }.filter { it.second.height > 0f }.map { "${it.first}:${it.second.top.toInt()}/${it.second.height.toInt()}" }
        assertTrue("the bottom dotted note ${bottom.pitch}@${bottom.start} is in sight above the panel: $at in $view, panel at $panel; chord ${chord.map { it.pitch }}; rows $rows",
            view.contains(at) && at.y < panel)
        compose.onRoot().performTouchInput { click(at) }
        settle()
        val now = written()
        assertTrue("a touch on the bottom dotted note writes its whole chord: wanted ${chord.map { it.pitch }} at $start, written ${now.filter { it.second == start }}",
            chord.all { (it.pitch to it.start) in now })
    }

    @Test
    fun grimeSimpleHindiTouchWritesTheChord() = touchTheFirstDottedChord("grime", TutoLevel.Facile, simple = true, lang = Lang.HI)

    @Test
    fun detroitProPortugueseTouchWritesTheChord() = touchTheFirstDottedChord("detroit", TutoLevel.Pro, simple = false, lang = Lang.PT_BR)

    @Test
    fun grimeSimpleHindiKeepsTheChordsInSight() {
        val shown = rollShownAbovePanel("grime", TutoLevel.Facile, simple = true, lang = Lang.HI)
        assertTrue("hi grime 200 %: ${shown.toInt()} dp of the roll above the panel", shown >= MIN_ROLL_DP)
    }

    @Test
    fun detroitProPortugueseKeepsTheChordsInSight() {
        val shown = rollShownAbovePanel("detroit", TutoLevel.Pro, simple = false, lang = Lang.PT_BR)
        assertTrue("pt-BR detroit Pro 200 %: ${shown.toInt()} dp of the roll above the panel", shown >= MIN_ROLL_DP)
    }

    private companion object {
        /** About a chord's rows (a triad spans a fifth: 8 rows) at the roll's smallest zoom (as T11G1ChordsAboveThePanelTest). */
        const val MIN_ROLL_DP = 72f
    }
}
