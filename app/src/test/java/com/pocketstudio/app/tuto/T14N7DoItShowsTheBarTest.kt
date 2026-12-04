package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 14, N7 (afrobeats Facile, seat lotA/b #37-#41): the rim's two cells of bar 1 touched, « Je le fais » folded the
 * card and the grid stayed on bar 1, the three cells left being in bar 2. Acceptance: « Après Je le fais, l'écran
 * montre la mesure demandée. »
 */
@RunWith(RobolectricTestRunner::class)
class T14N7DoItShowsTheBarTest {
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

    @After
    fun end() = scope.cancel()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun doItGoesToTheBarOfTheCellsLeft() {
        val target = TutoTarget.of("afrobeats")!!
        val flow = MutableStateFlow(target.blank())
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        ).also { k -> scope.launch { k.goes.collect { goes += it } }; idle() }
        c.start("afrobeats", TutoLevel.Facile)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { it.steps.any { s -> s.id == "rim_do" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "rim_do" })
        idle()
        val step = c.ui.value!!.current
        assertEquals("rim_do", step.id)
        // Two bars, as the seat had them.
        if (flow.value.drums.steps < 32) flow.value = flow.value.let { p -> p.copy(drums = p.drums.withSteps(32)) }
        val per = flow.value.stepsPerBar
        val (lane, cells) = TutoChecks.hint(step, target, flow.value.drums.steps)!!
        assertTrue("dotted cells in both bars", cells.any { it < per } && cells.any { it >= per })
        var p: Project = flow.value
        for (cell in cells.filter { it < per }) p = p.copy(drums = p.drums.toggle(lane, cell))
        flow.value = p
        idle(100)
        val n = goes.size
        c.doIt()
        idle(100)
        assertTrue("« Je le fais » went", goes.size > n)
        assertEquals("the pad of the cells", lane, goes.last().pad)
        assertEquals("the bar of the cells left", 1, goes.last().bar)
    }
}
