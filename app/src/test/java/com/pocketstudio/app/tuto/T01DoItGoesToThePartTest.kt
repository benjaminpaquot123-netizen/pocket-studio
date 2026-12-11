package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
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
 * T01, DIALOG-61: « Quand une étape du tuto demande le Drop, l'écran est sur le Drop. » A step that works in another
 * part than the one shown (« dans la partie « Drop », touche la toute première case… »): « Je le fais » puts that part
 * on the screen (it opened the grid of the part shown, the Montée's, the wrong screen).
 */
@RunWith(RobolectricTestRunner::class)
class T01DoItGoesToThePartTest {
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
    fun doItShowsThePartTheStepAsksFor() {
        val bad = ArrayList<String>()
        var checked = 0
        for (style in listOf("techno", "house", "dnb", "trance")) {
            val target = TutoTarget.of(style)!!
            val level = TutoLevel.Facile
            val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
            var p: Project = target.blank()
            var ask: Pair<String, Project>? = null
            for (s in steps) {
                if (ask == null && s.spot.isNotEmpty() && TutoChecks.need(s, p, target) is TutoNeed.Scene) ask = s.id to p
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            val (id, at) = ask ?: continue
            val flow = MutableStateFlow(at)
            val goes = ArrayList<TutoGo>()
            val c = TutoController(
                scope, "p-$style", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            scope.launch { c.goes.collect { goes += it } }
            idle()
            c.start(style, level)
            idle()
            val chapters = c.ui.value!!.chapters
            val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == id } }
            c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == id }); idle(200)
            val label = (c.ui.value!!.need as? TutoNeed.Scene)?.label ?: continue
            val n = goes.size
            c.doIt(); idle(300)
            val now = flow.value.allScenes[flow.value.scene].label
            if (!now.equals(label, ignoreCase = true)) bad += "$style/$id: « Je le fais » left the screen on « $now », not « $label »"
            if (goes.drop(n).isEmpty()) bad += "$style/$id: no screen opened"
            assertEquals("$style/$id: the step changed", id, c.ui.value!!.current.id)
            checked++
        }
        assertTrue("checked $checked", checked >= 2)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
