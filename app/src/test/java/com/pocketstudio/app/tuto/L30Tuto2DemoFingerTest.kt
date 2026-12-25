package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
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
 * Lot L30-TUTO-2, TUTOB-57 (tour 5/6 seats B b and B c, house Facile « swing »: « Montre-moi » and the finger tapped
 * in the step grid, nothing said where the Swing is): « Quand je touche Montre-moi, je vois le doigt aller sur le bon
 * réglage ou bouton. » In every course with a swing step, the demonstration leads to the Swing setting (spot
 * « rhythm.swing ») and its finger never goes to a grid cell.
 */
@RunWith(RobolectricTestRunner::class)
class L30Tuto2DemoFingerTest {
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

    @Test
    fun theSwingDemoFingerGoesToTheSwingSetting() {
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val step = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull { it.check == "swing" } ?: continue
            val flow = MutableStateFlow(upTo(style, level, step.id))
            var before: Project? = null
            val c = TutoController(
                scope, "p-$style-$level", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Quiet, debounceMs = 10,
                demoShow = { frame -> if (frame != null) { if (before == null) before = flow.value; flow.value = frame } else { before?.let { flow.value = it }; before = null } },
                frameMs = 20, holdMs = 50, fadeMs = 20,
            )
            val goes = ArrayList<TutoGo>()
            val listen = scope.launch { c.goes.collect { goes += it } }
            idle()
            c.start(style, level)
            val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == step.id } }
            c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == step.id })
            idle(100)
            goes.clear()
            assertTrue("$style $level: a demonstration", c.showMe())
            var cell = false
            await("$style $level: the demonstration over") {
                if (c.ui.value!!.gestureCell != null) cell = true
                c.ui.value!!.demo == null
            }
            listen.cancel()
            assertFalse("$style $level: the finger went to a grid cell", cell)
            assertTrue("$style $level: led to the Swing: $goes", goes.any { it.open?.spot == "rhythm.swing" })
            seen++
        }
        assertTrue("only $seen swing steps", seen >= 4)
    }
}
