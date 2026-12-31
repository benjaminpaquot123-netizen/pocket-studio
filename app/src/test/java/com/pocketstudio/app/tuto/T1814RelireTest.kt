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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot T18-14, V2-159: « Mon tuto est fini : je touche le chapitre 1 et je revois ses étapes. » The chapter touched moved
 * the course under the end's card, which stayed: nothing changed on the screen. Read again, a step shows; « Suivant » on
 * the last one brings the end's card back.
 */
@RunWith(RobolectricTestRunner::class)
class T1814RelireTest {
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

    private fun finished(style: String, level: TutoLevel): TutoController {
        val target = TutoTarget.of(style)!!
        val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        val store = MemoryStore()
        store.save("p1", TutoProgress(style, level, current = all.last().id, done = all.map { it.id }.toSet()))
        val flow = MutableStateFlow<Project>(target.song)
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = store,
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.resume()
        idle(200)
        return c
    }

    @Test
    fun aChapterTouchedInTheFinishedCourseShowsItsSteps() {
        for (style in listOf("techno", "jump_up")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val c = finished(style, level)
            assertTrue("$style $level: opened finished, its end's card", c.ui.value!!.finished && c.ui.value!!.endShown)
            c.goTo(0)
            idle()
            val first = c.ui.value!!
            assertEquals("$style $level", 0 to 0, first.chapter to first.step)
            assertFalse("$style $level: chapter 1 stays under the end's card", first.endShown)
            c.next()
            idle()
            assertFalse("$style $level: the next step too", c.ui.value!!.endShown)
            assertFalse("$style $level: « Suivant » goes on", c.ui.value!!.current == first.current)
            c.previous()
            idle()
            assertEquals("$style $level: « Précédent » goes back", first.current, c.ui.value!!.current)
            assertFalse("$style $level", c.ui.value!!.endShown)
            val chapters = c.ui.value!!.chapters
            c.goTo(chapters.lastIndex, chapters.last().steps.lastIndex)
            idle()
            assertFalse("$style $level: the last step is read too", c.ui.value!!.endShown)
            c.next()
            idle()
            assertTrue("$style $level: past the last step, the end's card", c.ui.value!!.endShown && c.ui.value!!.open)
        }
    }

    /** Fresh review, 10: another level opened while reading again, not finished there: it is no reading again. */
    @Test
    fun anotherLevelNotFinishedIsNotReadAgain() {
        val c = finished("techno", TutoLevel.Facile)
        c.goTo(0)
        idle()
        assertTrue(c.ui.value!!.rereading)
        c.setLevel(TutoLevel.Pro)
        idle()
        val u = c.ui.value!!
        assertFalse("Pro has steps left", u.finished)
        assertFalse("nothing is read again there", u.rereading)
    }
}
