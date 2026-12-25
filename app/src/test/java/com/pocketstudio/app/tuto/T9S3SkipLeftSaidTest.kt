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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 9, series 3, N2 (seat e, bass_end): « Suivant » touched twice on a step not made moved on without a word; the
 * next step showed as if the song were whole. Acceptance: « Si je passe une étape pas finie, le tuto me dit qu'elle
 * reste à faire. » Every style: a step to make, not made, two « Suivant »: the next step is shown, it says the one
 * left stays to do, and that step is not ticked.
 */
@RunWith(RobolectricTestRunner::class)
class T9S3SkipLeftSaidTest {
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

    private fun before(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chapters.flatMap { it.steps }) {
            if (s.id == id) return p
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        }
        error("$style: no step $id")
    }

    @Test
    fun aStepLeftUndoneIsSaidToStayToDo() {
        val left = com.pocketstudio.model.i18n.tr("Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera.")
        val bad = ArrayList<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val flow = MutableStateFlow(target.blank())
            val c = TutoController(
                scope, "p-$style", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.start(style, TutoLevel.Facile)
            idle()
            val chapters = c.ui.value!!.chapters
            val flat = chapters.flatMap { it.steps }
            // The first step to make (not an example, not « C'est fait ») that its project does not hold yet.
            val step = flat.dropLast(1).firstOrNull { s ->
                !s.manual && !s.listening && !TutoChecks.done(s, before(style, s.id), target)
            } ?: continue
            flow.value = before(style, step.id); idle(100)
            val ch = chapters.indexOfFirst { x -> x.steps.any { it.id == step.id } }
            c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == step.id }); idle(300)
            c.next(); idle(100)
            c.next(); idle(300)
            checked++
            val u = c.ui.value!!
            if (u.current.id == step.id) { bad += "$style/${step.id}: still on the step"; continue }
            if (step.id in u.progress.done) bad += "$style/${step.id}: ticked though left undone"
            if (u.made != left) bad += "$style/${step.id}: on ${u.current.id}, it says « ${u.made} »"
        }
        assertTrue("checked $checked styles", checked >= 5)
        assertEquals("${bad.size} steps left without a word:\n" + bad.joinToString("\n"), 0, bad.size)
    }
}
