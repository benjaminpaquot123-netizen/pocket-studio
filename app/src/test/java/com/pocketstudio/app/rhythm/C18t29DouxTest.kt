package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.app.tuto.TutoController
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.app.tuto.TutoStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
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
import com.pocketstudio.ui.PocketStudioTheme

/** V1-021: a step that asks for « Doux » on several cells: one gesture softens them all, the strong hits stay. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h2400dp")
class C18t29DouxTest {
    @get:Rule
    val compose = createComposeRule()

    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()
    private val store = MemoryStore()

    @After
    fun end() { scope.cancel(); TutoHints.reset() }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun settle() = repeat(40) { idle(50); Thread.sleep(5) }

    private fun controller(flow: MutableStateFlow<Project>) = TutoController(
        scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
        render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
    ).also { idle() }

    private class Case(val style: String, val level: TutoLevel, val step: TutoStep, val target: TutoTarget)

    /** The first step of a course that wants several soft hits among strong ones, on its line's first bar. */
    private fun case(): Case {
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (!s.check.startsWith("lane:") || s.check.endsWith(":rolls") || s.part.isNotBlank() || !TutoChecks.softChecked(s, target)) continue
                val pattern = target.line(TutoChecks.argOf(s.check))?.pattern ?: continue
                if ('X' in pattern && pattern.take(16).count { it == 'o' } >= 2) return Case(style, level, s, target)
            }
        }
        error("no such step")
    }

    @Test
    fun unSeulGesteAdoucitToutesLesCasesDemandees() {
        val k = case()
        val name = "${k.style}/${k.level}/${k.step.id}"
        val soft = TutoChecks.show(k.step, k.target.blank(), k.target)!!
        val lane = soft.drums.lanes.indexOfFirst { it.hits.isNotEmpty() }
        val loud = soft.copy(drums = soft.drums.copy(lanes = soft.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
        val flow = MutableStateFlow(loud)
        var edits = 0
        val c = TutoController(scope, "p1", flow, edit = { f -> edits++; flow.value = flow.value.f() }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10).also { idle() }
        c.start(k.style, k.level); idle()
        val u = c.ui.value!!
        val (ch, st) = u.placeOf(u.chapters.flatMap { it.steps }.first { it.id == k.step.id })
        c.goTo(ch, st); idle()
        TutoHints.active = true
        c.showHint(flow.value.drums.steps)
        val left = TutoChecks.softCellsLeft(c.ui.value!!.current, flow.value, k.target)
        assertTrue("witness $name: several cells to soften: $left", left.size >= 2)
        val strong = flow.value.drums.lanes[lane].hits.keys - left.map { it - 1 }.toSet()
        compose.setContent {
            val p by flow.collectAsState()
            PocketStudioTheme {
                RhythmScreen(project = p, transport = TransportUi(selectedPad = lane), live = { LiveUi() }, canUndo = false, canRedo = false, simple = true, actions = RhythmActions())
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("step_${left.first() - 1}").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("$name: a chip softens every cell asked at once", compose.onAllNodesWithTag("roll_soften_all", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        edits = 0
        compose.onNodeWithTag("roll_soften_all").performClick()
        compose.waitForIdle()
        assertEquals("one undo step", 1, edits)
        assertEquals(emptyList<Int>(), TutoChecks.softCellsLeft(c.ui.value!!.current, flow.value, k.target))
        assertTrue("$name: the strong hits stay strong", strong.isNotEmpty() && strong.all { flow.value.drums.lanes[lane].hits.getValue(it).velocity == 1f })
        assertTrue("$name: done", TutoChecks.done(k.step, flow.value, k.target))
    }

    /** One hit to soften on each of the role's two pads: the words name « Tous doux », so both sheets have it. */
    @Test
    fun unCoupSurChaquePadATousDoux() {
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            if (seen > 0) break
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull {
                it.check.startsWith("lane:") && it.part.isBlank() && TutoChecks.softChecked(it, target) && TutoChecks.lanesOf(TutoChecks.argOf(it.check), target).size > 1
            } ?: continue
            val (one, two) = TutoChecks.lanesOf(TutoChecks.argOf(s.check), target).sorted()
            val whole = TutoChecks.show(s, target.blank(), target)!!
            val loudAll = whole.copy(drums = whole.drums.copy(lanes = whole.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
            val cells = TutoChecks.softCellsLeft(s, loudAll, target).map { it - 1 }
            if (cells.size < 2) continue
            val (a, b) = cells
            val laid = whole.drums.lanes[one].hits
            val flow = MutableStateFlow(whole.copy(drums = whole.drums.copy(lanes = whole.drums.lanes.mapIndexed { i, l ->
                when (i) { one -> l.copy(hits = laid - b + (a to laid.getValue(a).copy(velocity = 1f))); two -> l.copy(hits = mapOf(b to laid.getValue(b).copy(velocity = 1f))); else -> l }
            })))
            val c = controller(flow)
            c.start(style, level); idle()
            val u = c.ui.value!!
            val (ch, st) = u.placeOf(u.chapters.flatMap { it.steps }.first { it.id == s.id })
            c.goTo(ch, st); idle()
            TutoHints.active = true
            c.showHint(flow.value.drums.steps)
            if (TutoChecks.softCellsLeft(c.ui.value!!.current, flow.value, target).size != 2) continue
            seen++
            compose.setContent {
                val p by flow.collectAsState()
                PocketStudioTheme {
                    RhythmScreen(project = p, transport = TransportUi(selectedPad = one), live = { LiveUi() }, canUndo = false, canRedo = false, simple = true, actions = RhythmActions())
                }
            }
            compose.waitForIdle()
            compose.onNodeWithTag("step_$a").performScrollTo().performTouchInput { longClick() }
            compose.waitForIdle()
            compose.onNodeWithTag("roll_soften_all").performClick()
            compose.waitForIdle()
            assertTrue("$style/${s.id}: both soft at once", TutoChecks.done(s, flow.value, target))
        }
        assertEquals("a step with two pads was found", 1, seen)
    }
}
