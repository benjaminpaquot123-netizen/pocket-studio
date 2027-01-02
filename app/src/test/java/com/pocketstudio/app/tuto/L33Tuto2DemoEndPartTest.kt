package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot TUTO-2, TUTOB-54 (tour 9, seat t9-28 a#11, gabber Pro, « make_break »): « Montre-moi » pointed at the song's
 * « + Nouvelle partie (copie de D · Drop) »; the demonstration ended under the finger, the card unfolded and the touch
 * landed on its « Créer la partie « Break » »: the Break was made from the Groove. Acceptance: « Quand je fais une copie
 * de Drop, la nouvelle partie est bien une copie de Drop. » The rule (as TUTOB-53 for « Suivant »): the card's button
 * touched right as the demonstration hands over makes nothing; later it works as ever.
 */
@RunWith(RobolectricTestRunner::class)
class L33Tuto2DemoEndPartTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private object Quiet : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!ok()) {
            idle(10)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun upTo(style: String, level: TutoLevel, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { ch -> ch.steps }) {
            if (s.id == id) break
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val q = TutoChecks.need(s, p, target, null)?.let { n -> TutoChecks.fulfil(n, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        return p
    }

    private fun hasBreak(p: Project) = p.allScenes.any { it.label.trim().equals("Break", ignoreCase = true) }

    @Test
    fun partButtonTouchedAsTheDemoHandsOverMakesNothing() {
        val flow = MutableStateFlow(upTo("gabber", TutoLevel.Pro, "make_break"))
        var before: Project? = null
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
            frameMs = 20, holdMs = 100, fadeMs = 50,
        )
        idle()
        c.start("gabber", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "make_break" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "make_break" })
        idle(100)
        assertEquals("make_break", c.ui.value!!.current.id)
        assertTrue("the card's button makes the part", c.ui.value!!.need is TutoNeed.Part)
        assertFalse("no Break yet", hasBreak(flow.value))
        assertTrue(c.showMe())
        await("the demonstration over") { c.ui.value!!.demo == null }
        assertFalse("the demonstration put the song back", hasBreak(flow.value))
        // The touch meant for the song's « copie de Drop », landing on the unfolded card's « Créer la partie ».
        c.fulfilNeed()
        idle(50)
        assertFalse("no Break made from the Groove by a touch meant for the song's button", hasBreak(flow.value))
        assertFalse("nothing said made: ${c.ui.value!!.made}", c.ui.value!!.made.orEmpty().contains("Break"))
        // Later, the card's button works as ever.
        idle(3_000)
        c.fulfilNeed()
        idle(50)
        assertTrue("then the button makes the Break", hasBreak(flow.value))
    }

    private fun breakStep(): Pair<MutableStateFlow<Project>, TutoController> {
        val flow = MutableStateFlow(upTo("gabber", TutoLevel.Pro, "make_break"))
        var before: Project? = null
        val c = TutoController(
            scope, "p3", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
            demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
            frameMs = 20, holdMs = 400, fadeMs = 50,
        )
        idle()
        c.start("gabber", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "make_break" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "make_break" })
        idle(100)
        assertEquals("make_break", c.ui.value!!.current.id)
        return flow to c
    }

    /** Review: past the grace, the first touch on the card's button makes the part (the grace expires on its own). */
    @Test
    fun partButtonTouchedAfterTheGraceMakesThePart() {
        val (flow, c) = breakStep()
        assertTrue(c.showMe())
        await("the demonstration over") { c.ui.value!!.demo == null }
        idle(1_500)
        c.fulfilNeed()
        idle(50)
        assertTrue("the Break made past the grace", hasBreak(flow.value))
    }

    /**
     * Review: « Montre-moi » again right after the last one ended, the card's button touched during it ends it and makes
     * the part (F036); the last demonstration's hand-over must not swallow that touch.
     */
    @Test
    fun aNewDemoForgetsTheLastHandOver() {
        val (flow, c) = breakStep()
        assertTrue(c.showMe())
        await("the demonstration over") { c.ui.value!!.demo == null }
        // Right away, inside the last one's grace: the touch during the new one is meant.
        assertTrue(c.showMe())
        assertTrue("the new demonstration on", c.ui.value!!.demo != null)
        c.fulfilNeed()
        // The demonstration's own frames show a Break: read the song once it is over.
        await("the demonstration over") { c.ui.value!!.demo == null }
        idle(50)
        assertTrue("the Break made by a touch during the new demonstration", hasBreak(flow.value))
    }

    /**
     * The same defect, said: the card's « Créer la partie » copies the Groove; with a Drop richer than the Groove, its
     * line said « copie de « Drop » » (the part with the most in it), a copy it did not make.
     */
    @Test
    fun theCardsPartSaysItCopiedTheGrooveEvenWhenTheDropHoldsMore() {
        val start = upTo("gabber", TutoLevel.Pro, "make_break")
        val groove = start.allScenes.indexOfFirst { it.label.trim() == "Groove" }
        assertTrue("a Groove", groove >= 0)
        val back = start.scene
        // The Groove without its clap: the Drop now holds more than it.
        val g = start.switchScene(groove)
        val clap = TutoChecks.laneOf("clap")
        assertTrue("a clap in the Groove", g.drums.lanes[clap].hits.isNotEmpty())
        val trimmed = g.copy(drums = g.drums.copy(lanes = g.drums.lanes.mapIndexed { i, l -> if (i == clap) l.copy(hits = emptyMap()) else l })).switchScene(back)
        val drop = trimmed.allScenes.first { it.label.trim() == "Drop" }
        assertTrue("the Drop holds more than the Groove", TutoChecks.bricks(drop).size > TutoChecks.bricks(trimmed.allScenes[groove]).size)
        val flow = MutableStateFlow(trimmed)
        val c = TutoController(
            scope, "p2", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
        )
        idle()
        c.start("gabber", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "make_break" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "make_break" })
        idle(100)
        c.fulfilNeed()
        idle(50)
        assertTrue("the Break made", hasBreak(flow.value))
        val said = c.ui.value!!.made.orEmpty()
        assertFalse("not said a copy of the Drop: $said", said.contains("Drop"))
        assertTrue("said a copy of the Groove: $said", said.contains("copie du Groove"))
    }
}
