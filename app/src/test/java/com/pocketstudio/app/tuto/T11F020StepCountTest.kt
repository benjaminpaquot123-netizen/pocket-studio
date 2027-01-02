package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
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

@RunWith(RobolectricTestRunner::class)
class T11F020StepCountTest {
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

    private fun idle(ms: Long = 50) = repeat((ms / 25).toInt().coerceAtLeast(2)) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(25)); Thread.sleep(5) }

    /**
     * Tour 11, T1 (F020, t9-73, t9-57): the words moved on to the next action while « Étape 1/4 » stayed. Each time
     * the step's words change, the step counter the panel shows (ui.step of ui.chapter) is that step's own place.
     */
    @Test
    fun theCounterFollowsTheWords() {
        for (style in listOf("techno", "detroit", "house")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            val store = MemoryStore()
            store.save("p1", TutoProgress(style, level, current = chapters[0].steps[0].id))
            val flow = MutableStateFlow<Project>(target.blank())
            val c = TutoController(
                scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
                render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
            )
            idle()
            c.resume()
            idle(100)
            var words = ""
            var moves = 0
            repeat(chapters.sumOf { it.steps.size } * 2 + 4) {
                val u = c.ui.value!!
                if (u.atEnd) return@repeat
                val now = u.current.textFor(level)
                val ch = u.chapters[u.chapter]
                assertEquals("$style $level ${u.current.id}: « Étape n » is the step whose words are shown", ch.steps.indexOf(u.current), u.step)
                if (now != words) { moves++; words = now }
                c.next()
                idle(60)
            }
            assertTrue("$style $level: the walk went through the course ($moves)", moves > chapters.size)
        }
    }
}
